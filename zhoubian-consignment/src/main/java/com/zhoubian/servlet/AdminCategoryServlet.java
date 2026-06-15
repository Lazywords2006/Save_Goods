package com.zhoubian.servlet;

import com.zhoubian.entity.Category;
import com.zhoubian.service.CategoryService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/categories")
public class AdminCategoryServlet extends HttpServlet {
    private final CategoryService categoryService = new CategoryService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        takeFlash(request);
        String editId = request.getParameter("editId");
        if (editId != null && !editId.trim().isEmpty()) {
            try {
                Category editCategory = categoryService.getCategory(editId);
                if (editCategory == null) {
                    request.setAttribute("error", "分类不存在。");
                } else {
                    request.setAttribute("editCategory", editCategory);
                }
            } catch (IllegalArgumentException e) {
                request.setAttribute("error", e.getMessage());
            } catch (SQLException e) {
                throw new ServletException("加载分类信息失败。", e);
            }
        }
        loadPage(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String op = request.getParameter("op");
        try {
            if ("add".equals(op)) {
                categoryService.addCategory(request.getParameter("name"), request.getParameter("sortOrder"));
                putFlash(request, "分类已新增。");
            } else if ("update".equals(op)) {
                categoryService.updateCategory(
                        request.getParameter("id"),
                        request.getParameter("name"),
                        request.getParameter("sortOrder"));
                putFlash(request, "分类已更新。");
            } else if ("delete".equals(op)) {
                categoryService.deleteCategory(request.getParameter("id"));
                putFlash(request, "分类已删除。");
            } else {
                throw new IllegalArgumentException("未知操作。");
            }
            response.sendRedirect(request.getContextPath() + "/admin/categories");
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            loadPage(request, response);
        } catch (SQLException e) {
            throw new ServletException("保存分类失败。", e);
        }
    }

    private void loadPage(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("categories", categoryService.listCategories());
            request.getRequestDispatcher("/admin/categories.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("加载分类管理页面失败。", e);
        }
    }

    private void putFlash(HttpServletRequest request, String message) {
        request.getSession().setAttribute("flash", message);
    }

    private void takeFlash(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        Object flash = session.getAttribute("flash");
        if (flash != null) {
            request.setAttribute("success", flash);
            session.removeAttribute("flash");
        }
    }
}
