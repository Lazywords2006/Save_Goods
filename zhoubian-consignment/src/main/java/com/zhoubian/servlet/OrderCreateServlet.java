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

@WebServlet("/order/create")
public class OrderCreateServlet extends HttpServlet {
    private final OrderService orderService = new OrderService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("loginUser");
        try {
            String orderNo = orderService.createOnlineOrder(parseInt(request.getParameter("goodsId")), user);
            request.getSession().setAttribute("flash", "下单成功，订单号：" + orderNo);
            response.sendRedirect(request.getContextPath() + "/member/orders");
        } catch (IllegalArgumentException e) {
            request.getSession().setAttribute("flash", e.getMessage());
            response.sendRedirect(request.getContextPath() + "/home");
        } catch (SQLException e) {
            throw new ServletException("创建订单失败。", e);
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
