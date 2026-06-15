package com.zhoubian.servlet;

import com.zhoubian.entity.Goods;
import com.zhoubian.service.CatalogService;
import com.zhoubian.service.GoodsService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/intake")
public class AdminIntakeServlet extends HttpServlet {
    private final CatalogService catalogService = new CatalogService();
    private final GoodsService goodsService = new GoodsService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        loadForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Goods goods = buildGoods(request);
        try {
            goodsService.createPendingGoods(goods);
            request.setAttribute("success", "待认领商品已建立。");
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("formGoods", goods);
        } catch (SQLException e) {
            throw new ServletException("建立待认领商品失败。", e);
        }
        loadForm(request, response);
    }

    private void loadForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("categories", catalogService.listCategories());
            request.setAttribute("pendingGoods", goodsService.listPendingGoods());
            request.getRequestDispatcher("/admin/intake.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("加载粗分入库页面失败。", e);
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
}
