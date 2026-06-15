package com.zhoubian.servlet;

import com.zhoubian.service.GoodsService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/member/pending")
public class MemberPendingServlet extends HttpServlet {
    private final GoodsService goodsService = new GoodsService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("pendingGoods", goodsService.listPendingGoods());
            request.getRequestDispatcher("/member/pending.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("加载待认领列表失败。", e);
        }
    }
}
