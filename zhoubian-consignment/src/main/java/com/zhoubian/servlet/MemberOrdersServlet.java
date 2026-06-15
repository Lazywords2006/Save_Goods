package com.zhoubian.servlet;

import com.zhoubian.entity.User;
import com.zhoubian.service.OrderService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/member/orders")
public class MemberOrdersServlet extends HttpServlet {
    private final OrderService orderService = new OrderService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("loginUser");
        try {
            request.setAttribute("orders", orderService.listMyOrders(user.getId()));
            request.getRequestDispatcher("/member/orders.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("加载我的订单失败。", e);
        }
    }
}
