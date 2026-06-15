package com.zhoubian.servlet;

import com.zhoubian.entity.User;
import com.zhoubian.service.CatalogService;
import com.zhoubian.service.OrderService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/orders")
public class AdminOrderServlet extends HttpServlet {
    private final OrderService orderService = new OrderService();
    private final CatalogService catalogService = new CatalogService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        takeNotice(request);
        loadPage(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User operator = (User) request.getSession().getAttribute("loginUser");
        String op = request.getParameter("op");
        try {
            if ("offlineSale".equals(op)) {
                String orderNo = orderService.createOfflineOrder(
                        request.getParameter("goodsId"),
                        request.getParameter("outImage"),
                        request.getParameter("outOcrText"),
                        operator);
                putNotice(request, "success", "线下成交已完成，订单号：" + orderNo);
            } else if ("pickup".equals(op)) {
                orderService.pickupOrder(
                        request.getParameter("orderId"),
                        request.getParameter("outImage"),
                        request.getParameter("outOcrText"),
                        operator);
                putNotice(request, "success", "订单已核销出库。");
            } else {
                throw new IllegalArgumentException("未知操作。");
            }
        } catch (IllegalArgumentException e) {
            putNotice(request, "error", e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("处理订单失败。", e);
        }
        response.sendRedirect(request.getContextPath() + "/admin/orders"
                + buildOrderQuery(request.getParameter("channel"), request.getParameter("pickupStatus")));
    }

    private void loadPage(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String channel = normalizeChannel(request.getParameter("channel"));
            String pickupStatus = normalizePickupStatus(request.getParameter("pickupStatus"));
            int categoryId = parseInt(request.getParameter("categoryId"));
            String keyword = request.getParameter("keyword");

            request.setAttribute("channel", channel);
            request.setAttribute("pickupStatus", pickupStatus);
            request.setAttribute("keyword", keyword);
            request.setAttribute("categoryId", categoryId);
            request.setAttribute("orders", orderService.listAdminOrders(channel, pickupStatus));
            request.setAttribute("categories", catalogService.listCategories());
            request.setAttribute("saleGoods", catalogService.listOnSaleGoods(keyword, categoryId));
            request.getRequestDispatcher("/admin/orders.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("加载订单管理页面失败。", e);
        }
    }

    private String buildOrderQuery(String channel, String pickupStatus) {
        String cleanChannel = normalizeChannel(channel);
        String cleanPickupStatus = normalizePickupStatus(pickupStatus);
        return "?channel=" + cleanChannel + "&pickupStatus=" + cleanPickupStatus;
    }

    private String normalizeChannel(String channel) {
        if ("online".equals(channel) || "offline".equals(channel)) {
            return channel;
        }
        return "all";
    }

    private String normalizePickupStatus(String pickupStatus) {
        if ("pending".equals(pickupStatus) || "picked".equals(pickupStatus)) {
            return pickupStatus;
        }
        return "all";
    }

    private int parseInt(String value) {
        try {
            return value == null || value.trim().isEmpty() ? 0 : Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void putNotice(HttpServletRequest request, String type, String message) {
        request.getSession().setAttribute(type, message);
    }

    private void takeNotice(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        moveNotice(request, session, "success");
        moveNotice(request, session, "error");
    }

    private void moveNotice(HttpServletRequest request, HttpSession session, String type) {
        Object notice = session.getAttribute(type);
        if (notice != null) {
            request.setAttribute(type, notice);
            session.removeAttribute(type);
        }
    }
}
