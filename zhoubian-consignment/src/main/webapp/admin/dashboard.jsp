<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>管理后台 - 周边寄售平台</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<header class="topbar">
    <div class="topbar-inner">
        <div class="brand">
            <div class="brand-title">管理后台</div>
            <div class="brand-subtitle">周边寄售平台</div>
        </div>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/home">前台首页</a>
            <a href="${pageContext.request.contextPath}/admin/categories">分类管理</a>
            <a href="${pageContext.request.contextPath}/admin/orders">订单出库</a>
            <a href="${pageContext.request.contextPath}/admin/settlements">结算管理</a>
            <a href="${pageContext.request.contextPath}/logout">退出</a>
        </nav>
    </div>
</header>

<main class="page">
    <div class="panel">
        <h1>管理员工作台</h1>
        <p>会员自助发布周边寄售；管理员负责分类维护、线下/线上成交、出库核销与订单结算。</p>
        <div class="summary-grid">
            <div class="summary-item">
                <div class="summary-label">登录身份</div>
                <div class="summary-value"><c:out value="${sessionScope.loginUser.realName}"/>（管理员）</div>
            </div>
            <div class="summary-item">
                <div class="summary-label">主要工作</div>
                <div class="summary-value">出库核销 · 订单结算</div>
            </div>
        </div>
        <div class="actions" style="margin-top: 14px;">
            <a class="button" href="${pageContext.request.contextPath}/admin/orders">订单与出库</a>
            <a class="button button-secondary" href="${pageContext.request.contextPath}/admin/settlements">处理结算</a>
            <a class="button button-secondary" href="${pageContext.request.contextPath}/admin/categories">维护分类</a>
        </div>
    </div>
</main>
</body>
</html>
