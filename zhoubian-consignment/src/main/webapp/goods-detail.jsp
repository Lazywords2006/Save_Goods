<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title><c:out value="${goods.title}"/> - 商品详情</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<header class="topbar">
    <div class="topbar-inner">
        <div class="brand">
            <div class="brand-title">商品详情</div>
            <div class="brand-subtitle">周边寄售平台</div>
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
        <h1><c:out value="${goods.title}"/></h1>
        <c:if test="${not empty goods.image}">
            <div class="goods-thumb" style="max-width:320px;margin-bottom:16px;">
                <img src="${pageContext.request.contextPath}/image/${fn:escapeXml(goods.image)}"
                     alt="商品图片" style="width:100%;border-radius:8px;">
            </div>
        </c:if>
        <p><c:out value="${goods.description}"/></p>
        <div class="summary-grid">
            <div class="summary-item">
                <div class="summary-label">价格</div>
                <div class="summary-value">￥${goods.price}</div>
            </div>
            <div class="summary-item">
                <div class="summary-label">分类 / 作品</div>
                <div class="summary-value"><c:out value="${goods.category.name}"/> / <c:out value="${goods.ipName}"/></div>
            </div>
            <div class="summary-item">
                <div class="summary-label">存放位置</div>
                <div class="summary-value"><c:out value="${goods.location}"/></div>
            </div>
        </div>
        <ul class="placeholder-list">
            <li>品相：<c:out value="${goods.quality}"/></li>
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
