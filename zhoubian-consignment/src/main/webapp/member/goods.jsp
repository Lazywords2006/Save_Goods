<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>我的寄售品 - 周边寄售管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<header class="topbar">
    <div class="topbar-inner">
        <div class="brand">
            <div class="brand-title">我的寄售品</div>
            <div class="brand-subtitle">查看自己认领后的寄售记录</div>
        </div>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/home">首页</a>
            <a href="${pageContext.request.contextPath}/member/pending">待认领</a>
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
                        <td>${goods.title}</td>
                        <td>${goods.category.name}</td>
                        <td>￥${goods.price}</td>
                        <td>${goods.location}</td>
                        <td><span class="status">${goods.statusText}</span></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty goodsList}">
                    <tr><td colspan="6">还没有寄售记录，可以先去待认领列表认领商品。</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</main>
</body>
</html>
