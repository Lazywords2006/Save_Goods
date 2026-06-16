<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>我的寄售品 - 周边寄售平台</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<header class="topbar">
    <div class="topbar-inner">
        <div class="brand">
            <div class="brand-title">我的寄售品</div>
            <div class="brand-subtitle">我发布的周边寄售</div>
        </div>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/home">首页</a>
            <a href="${pageContext.request.contextPath}/member/publish">发布寄售</a>
            <a href="${pageContext.request.contextPath}/member/orders">我的订单</a>
        </nav>
    </div>
</header>

<main class="page">
    <section class="panel">
        <h1>我的寄售品</h1>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>品名</th>
                    <th>分类</th>
                    <th>价格</th>
                    <th>货架区</th>
                    <th>状态</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${goodsList}" var="goods">
                    <tr>
                        <td>${goods.id}</td>
                        <td><c:out value="${goods.title}"/></td>
                        <td><c:out value="${goods.category.name}"/></td>
                        <td>￥${goods.price}</td>
                        <td><c:out value="${goods.location}"/></td>
                        <td><span class="status">${goods.statusText}</span></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty goodsList}">
                    <tr><td colspan="6">还没有寄售记录，点「发布寄售」上架周边。</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</main>
</body>
</html>
