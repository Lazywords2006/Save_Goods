package com.zhoubian.servlet;

import com.zhoubian.entity.Goods;
import com.zhoubian.entity.User;
import com.zhoubian.service.CatalogService;
import com.zhoubian.service.GoodsService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/member/claim")
public class MemberClaimServlet extends HttpServlet {
    private final CatalogService catalogService = new CatalogService();
    private final GoodsService goodsService = new GoodsService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        loadClaimPage(request, response, null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = parseInt(request.getParameter("id"));
        User user = (User) request.getSession().getAttribute("loginUser");
        Goods goods = buildGoods(request);
        try {
            goodsService.claimGoods(id, user.getId(), goods);
            response.sendRedirect(request.getContextPath() + "/member/goods");
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("formGoods", goods);
            loadClaimPage(request, response, goods);
        } catch (SQLException e) {
            throw new ServletException("认领商品失败。", e);
        }
    }

    private void loadClaimPage(HttpServletRequest request, HttpServletResponse response, Goods formGoods)
            throws ServletException, IOException {
        try {
            int id = parseInt(request.getParameter("id"));
            Goods goods = goodsService.getGoods(id);
            if (goods == null || goods.getStatus() != 0) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("goods", goods);
            request.setAttribute("formGoods", formGoods == null ? goods : formGoods);
            request.setAttribute("categories", catalogService.listCategories());
            request.getRequestDispatcher("/member/claim.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("加载认领页面失败。", e);
        }
    }

    private Goods buildGoods(HttpServletRequest request) {
        return goodsService.buildGoodsFromForm(
                request.getParameter("title"),
                request.getParameter("tagName"),
                request.getParameter("ipName"),
                request.getParameter("categoryId"),
                request.getParameter("price"),
                request.getParameter("commissionRate"),
                request.getParameter("quality"),
                request.getParameter("description"),
                request.getParameter("image"),
                request.getParameter("location"));
    }

    private int parseInt(String value) {
        try {
            return value == null ? 0 : Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
