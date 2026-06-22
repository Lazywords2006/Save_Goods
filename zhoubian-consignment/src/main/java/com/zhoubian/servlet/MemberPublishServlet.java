package com.zhoubian.servlet;

import com.zhoubian.entity.Goods;
import com.zhoubian.entity.User;
import com.zhoubian.service.CatalogService;
import com.zhoubian.service.GoodsService;
import com.zhoubian.util.UploadUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** 会员自助发布寄售：填写通行证信息 + 上传截图，直接上架在售。 */
@WebServlet("/member/publish")
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 5 * 1024 * 1024, maxRequestSize = 10 * 1024 * 1024)
public class MemberPublishServlet extends HttpServlet {
    private final CatalogService catalogService = new CatalogService();
    private final GoodsService goodsService = new GoodsService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        loadForm(request, response, null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("loginUser");
        Goods goods = buildGoods(request);
        String savedImage = null;
        boolean committed = false;
        try {
            savedImage = UploadUtil.save(request.getPart("image"), "goods");
            goods.setImage(savedImage);
            goodsService.publishGoods(goods, user.getId());
            committed = true;
            response.sendRedirect(request.getContextPath() + "/member/goods");
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            loadForm(request, response, goods);
        } catch (IllegalStateException e) {
            request.setAttribute("error", "图片上传失败：图片不能超过 5MB。");
            loadForm(request, response, goods);
        } catch (IOException | ServletException e) {
            request.setAttribute("error", "图片上传失败，请重新选择图片后再试。");
            loadForm(request, response, goods);
        } catch (SQLException e) {
            throw new ServletException("发布寄售失败。", e);
        } finally {
            if (!committed) {
                UploadUtil.delete(savedImage); // 校验/入库失败时清理已落盘的孤儿图片
            }
        }
    }

    private void loadForm(HttpServletRequest request, HttpServletResponse response, Goods formGoods)
            throws ServletException, IOException {
        try {
            request.setAttribute("categories", catalogService.listCategories());
            request.setAttribute("formGoods", formGoods);
            request.getRequestDispatcher("/member/publish.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("加载发布页面失败。", e);
        }
    }

    private Goods buildGoods(HttpServletRequest request) {
        return goodsService.buildGoodsFromForm(
                request.getParameter("title"),
                request.getParameter("tagName"),
                request.getParameter("ipName"),
                request.getParameter("categoryId"),
                request.getParameter("price"),
                null,
                request.getParameter("quality"),
                request.getParameter("description"),
                null,
                request.getParameter("location"));
    }
}
