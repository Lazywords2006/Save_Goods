package com.zhoubian.servlet;

import com.zhoubian.entity.User;
import com.zhoubian.service.GoodsService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/member/goods")
public class MemberGoodsServlet extends HttpServlet {
    private final GoodsService goodsService = new GoodsService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("loginUser");
        try {
            request.setAttribute("goodsList", goodsService.listMyGoods(user.getId()));
            request.getRequestDispatcher("/member/goods.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("加载我的寄售品失败。", e);
        }
    }
}
