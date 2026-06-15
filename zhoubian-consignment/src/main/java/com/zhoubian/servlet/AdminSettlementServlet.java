package com.zhoubian.servlet;

import com.zhoubian.service.SettlementService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/settlements")
public class AdminSettlementServlet extends HttpServlet {
    private final SettlementService settlementService = new SettlementService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        takeNotice(request);
        loadPage(request, response, normalizeStatus(request.getParameter("status")));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String status = normalizeStatus(request.getParameter("status"));
        try {
            if (!"settle".equals(request.getParameter("op"))) {
                throw new IllegalArgumentException("未知操作。");
            }
            settlementService.settle(request.getParameter("id"));
            putNotice(request, "success", "结算已确认，卖家余额已更新。");
        } catch (IllegalArgumentException e) {
            putNotice(request, "error", e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("确认结算失败。", e);
        }
        response.sendRedirect(request.getContextPath() + "/admin/settlements?status=" + status);
    }

    private void loadPage(HttpServletRequest request, HttpServletResponse response, String status)
            throws ServletException, IOException {
        try {
            request.setAttribute("status", status);
            request.setAttribute("settlements", settlementService.listSettlements(status));
            request.getRequestDispatcher("/admin/settlements.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("加载结算管理页面失败。", e);
        }
    }

    private String normalizeStatus(String status) {
        if ("pending".equals(status) || "settled".equals(status)) {
            return status;
        }
        return "all";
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
