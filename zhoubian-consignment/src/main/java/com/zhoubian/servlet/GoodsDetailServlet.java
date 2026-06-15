package com.zhoubian.servlet;

import com.zhoubian.entity.Goods;
import com.zhoubian.service.CatalogService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/goods/detail")
public class GoodsDetailServlet extends HttpServlet {
    private final CatalogService catalogService = new CatalogService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Goods goods = catalogService.getGoods(parseInt(request.getParameter("id")));
            if (goods == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("goods", goods);
            request.getRequestDispatcher("/goods-detail.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("加载商品详情失败。", e);
        }
    }

    private int parseInt(String value) {
        try {
            return value == null ? 0 : Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
