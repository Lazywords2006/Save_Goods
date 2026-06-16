<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>分类管理 - 周边寄售平台</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<header class="topbar">
    <div class="topbar-inner">
        <div class="brand">
            <div class="brand-title">分类管理</div>
            <div class="brand-subtitle">维护商品分类和前台展示顺序</div>
        </div>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/admin/dashboard">后台首页</a>
            <a href="${pageContext.request.contextPath}/admin/orders">订单出库</a>
            <a href="${pageContext.request.contextPath}/admin/settlements">结算管理</a>
            <a href="${pageContext.request.contextPath}/home">前台首页</a>
        </nav>
    </div>
</header>

<main class="page">
    <section class="panel">
        <c:set var="isEdit" value="${not empty editCategory or param.op == 'update'}" />
        <h1>${isEdit ? '编辑分类' : '新增分类'}</h1>
        <p>分类会用于粗分入库和前台筛选，排序号越小越靠前。</p>
        <c:if test="${not empty error}"><div class="alert"><c:out value="${error}"/></div></c:if>
        <c:if test="${not empty success}"><div class="flash"><c:out value="${success}"/></div></c:if>

        <form class="form" action="${pageContext.request.contextPath}/admin/categories" method="post">
            <input type="hidden" name="op" value="${isEdit ? 'update' : 'add'}">
            <c:if test="${isEdit}">
                <input type="hidden" name="id" value="${fn:escapeXml(not empty editCategory ? editCategory.id : param.id)}">
            </c:if>
            <div class="summary-grid two-cols">
                <div class="field">
                    <label>分类名称</label>
                    <input name="name" maxlength="50"
                           value="${fn:escapeXml(not empty editCategory ? editCategory.name : param.name)}" required>
                </div>
                <div class="field">
                    <label>排序号</label>
                    <input name="sortOrder" value="${fn:escapeXml(not empty editCategory ? editCategory.sortOrder : param.sortOrder)}"
                           placeholder="例如 10">
                </div>
            </div>
            <div class="actions">
                <button class="button" type="submit">${isEdit ? '保存修改' : '新增分类'}</button>
                <c:if test="${isEdit}">
                    <a class="button button-secondary" href="${pageContext.request.contextPath}/admin/categories">取消编辑</a>
                </c:if>
            </div>
        </form>
    </section>

    <section class="panel" style="margin-top: 20px;">
        <h1>分类列表</h1>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>分类名称</th>
                    <th>排序号</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${categories}" var="category">
                    <tr>
                        <td>${category.id}</td>
                        <td><c:out value="${category.name}"/></td>
                        <td>${category.sortOrder}</td>
                        <td>
                            <div class="row-actions">
                                <a class="button button-secondary button-small"
                                   href="${pageContext.request.contextPath}/admin/categories?editId=${category.id}">编辑</a>
                                <form class="inline-form" action="${pageContext.request.contextPath}/admin/categories"
                                      method="post" onsubmit="return confirm('确定删除该分类吗？');">
                                    <input type="hidden" name="op" value="delete">
                                    <input type="hidden" name="id" value="${category.id}">
                                    <button class="button button-danger button-small" type="submit">删除</button>
                                </form>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty categories}">
                    <tr>
                        <td colspan="4" class="empty-cell">暂无分类，请先新增。</td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</main>
</body>
</html>
