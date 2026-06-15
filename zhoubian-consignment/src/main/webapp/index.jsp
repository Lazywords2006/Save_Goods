<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>周边寄售管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<header class="topbar">
    <div class="topbar-inner">
        <div class="brand">
            <div class="brand-title">周边寄售管理系统</div>
            <div class="brand-subtitle">自助寄售 · 入库认领 · 到店取货</div>
        </div>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/home">首页</a>
            <c:choose>
                <c:when test="${empty sessionScope.loginUser}">
                    <a class="button button-secondary" href="${pageContext.request.contextPath}/login">登录</a>
                    <a class="button" href="${pageContext.request.contextPath}/register">注册</a>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/member/pending">待认领</a>
                    <a href="${pageContext.request.contextPath}/member/goods">我的寄售</a>
                    <a href="${pageContext.request.contextPath}/member/orders">我的订单</a>
                    <c:if test="${sessionScope.loginUser.admin}">
                        <a href="${pageContext.request.contextPath}/admin/dashboard">后台</a>
                    </c:if>
                    <span class="nav-user">${sessionScope.loginUser.realName}</span>
                    <a class="button button-secondary" href="${pageContext.request.contextPath}/logout">退出</a>
                </c:otherwise>
            </c:choose>
        </nav>
    </div>
</header>

<main class="page">
    <c:if test="${not empty sessionScope.flash}">
        <div class="flash">${sessionScope.flash}</div>
        <c:remove var="flash" scope="session"/>
    </c:if>

    <section class="panel">
        <h1>在售周边</h1>
        <p>线上浏览，下单后到店取货；线下成交也可由店员进行出库认领核销。</p>

        <div class="toolbar">
            <form class="search-form" action="${pageContext.request.contextPath}/home" method="get">
                <input name="keyword" type="text" value="${keyword}" placeholder="搜索品名 / IP / 描述">
                <select name="categoryId">
                    <option value="0">全部分类</option>
                    <c:forEach items="${categories}" var="category">
                        <option value="${category.id}" <c:if test="${categoryId == category.id}">selected</c:if>>
                            ${category.name}
                        </option>
                    </c:forEach>
                </select>
                <button class="button" type="submit">查询</button>
            </form>
            <c:if test="${not empty sessionScope.loginUser}">
                <a class="button button-secondary" href="${pageContext.request.contextPath}/member/pending">去认领商品</a>
            </c:if>
        </div>

        <c:choose>
            <c:when test="${empty goodsList}">
                <ul class="placeholder-list">
                    <li>暂无在售商品。管理员可以先进入后台粗分入库，再由会员认领上架。</li>
                    <li>管理员入口：使用 `admin / admin123` 登录后进入后台。</li>
                </ul>
            </c:when>
            <c:otherwise>
                <div class="goods-grid">
                    <c:forEach items="${goodsList}" var="goods">
                        <article class="goods-card">
                            <div class="goods-thumb">
                                <c:choose>
                                    <c:when test="${empty goods.image}">暂无图片</c:when>
                                    <c:otherwise>${goods.image}</c:otherwise>
                                </c:choose>
                            </div>
                            <div class="goods-body">
                                <h2 class="goods-title">${goods.title}</h2>
                                <div class="goods-meta">
                                    分类：${goods.category.name}<br>
                                    IP：${goods.ipName}<br>
                                    货架：${goods.location}
                                </div>
                                <div class="price">￥${goods.price}</div>
                                <div class="actions" style="margin-top: 12px;">
                                    <a class="button button-secondary" href="${pageContext.request.contextPath}/goods/detail?id=${goods.id}">查看详情</a>
                                </div>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</body>
</html>
