<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>后台首页 - 周边寄售管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<header class="topbar">
    <div class="topbar-inner">
        <div class="brand">
            <div class="brand-title">后台管理</div>
            <div class="brand-subtitle">粗分入库、认领核销、结算统计</div>
        </div>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/home">前台首页</a>
            <a href="${pageContext.request.contextPath}/admin/intake">粗分入库</a>
            <a href="${pageContext.request.contextPath}/admin/categories">分类管理</a>
            <a href="${pageContext.request.contextPath}/admin/orders">订单出库</a>
            <a href="${pageContext.request.contextPath}/admin/settlements">结算管理</a>
            <a class="button button-secondary" href="${pageContext.request.contextPath}/logout">退出</a>
        </nav>
    </div>
</header>

<main class="page">
    <section class="panel">
        <h1>管理员工作台</h1>
        <p>当前已接入粗分入库、分类维护、线下收银、出库核销和订单结算，后续可继续扩展退回登记和数据统计。</p>
        <div class="summary-grid">
            <div class="summary-item">
                <div class="summary-label">已完成</div>
                <div class="summary-value">入库 / 分类 / 订单</div>
            </div>
            <div class="summary-item">
                <div class="summary-label">下一步</div>
                <div class="summary-value">退回登记</div>
            </div>
            <div class="summary-item">
                <div class="summary-label">角色</div>
                <div class="summary-value">${sessionScope.loginUser.realName}</div>
            </div>
        </div>
        <div class="actions" style="margin-top: 22px;">
            <a class="button" href="${pageContext.request.contextPath}/admin/intake">建立待认领商品</a>
            <a class="button button-secondary" href="${pageContext.request.contextPath}/admin/categories">维护分类</a>
            <a class="button button-secondary" href="${pageContext.request.contextPath}/admin/orders">订单出库</a>
            <a class="button button-secondary" href="${pageContext.request.contextPath}/admin/settlements">处理结算</a>
        </div>
    </section>
</main>
</body>
</html>
