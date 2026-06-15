<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>${goods.title} - 商品详情</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<header class="topbar">
    <div class="topbar-inner">
        <div class="brand">
            <div class="brand-title">商品详情</div>
            <div class="brand-subtitle">周边寄售管理系统</div>
        </div>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/home">返回首页</a>
            <c:if test="${not empty sessionScope.loginUser}">
                <a href="${pageContext.request.contextPath}/member/orders">我的订单</a>
            </c:if>
        </nav>
    </div>
</header>

<main class="page">
    <section class="panel">
        <h1>${goods.title}</h1>
        <p>${goods.description}</p>
        <div class="summary-grid">
            <div class="summary-item">
                <div class="summary-label">价格</div>
                <div class="summary-value">￥${goods.price}</div>
            </div>
            <div class="summary-item">
                <div class="summary-label">分类 / IP</div>
                <div class="summary-value">${goods.category.name} / ${goods.ipName}</div>
            </div>
            <div class="summary-item">
                <div class="summary-label">货架区</div>
                <div class="summary-value">${goods.location}</div>
            </div>
        </div>
        <ul class="placeholder-list">
            <li>品相：${goods.quality}</li>
            <li>价签姓名：${goods.tagName}</li>
            <li>图片文件：${goods.image}</li>
        </ul>
        <div class="actions" style="margin-top: 22px;">
            <c:choose>
                <c:when test="${empty sessionScope.loginUser}">
                    <a class="button" href="${pageContext.request.contextPath}/login">登录后下单</a>
                </c:when>
                <c:otherwise>
                    <form action="${pageContext.request.contextPath}/order/create" method="post">
                        <input type="hidden" name="goodsId" value="${goods.id}">
                        <button class="button" type="submit">模拟付款并下单</button>
                    </form>
                </c:otherwise>
            </c:choose>
            <a class="button button-secondary" href="${pageContext.request.contextPath}/home">继续浏览</a>
        </div>
    </section>
</main>
</body>
</html>
