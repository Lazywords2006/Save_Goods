<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>我的订单 - 周边寄售平台</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<header class="topbar">
    <div class="topbar-inner">
        <div class="brand">
            <div class="brand-title">我的订单</div>
            <div class="brand-subtitle">线上下单，到店取货</div>
        </div>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/home">首页</a>
            <a href="${pageContext.request.contextPath}/member/goods">我的寄售</a>
        </nav>
    </div>
</header>

<main class="page">
    <c:if test="${not empty sessionScope.flash}">
        <div class="flash"><c:out value="${sessionScope.flash}"/></div>
        <c:remove var="flash" scope="session"/>
    </c:if>
    <section class="panel">
        <h1>订单记录</h1>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                <tr>
                    <th>订单号</th>
                    <th>商品</th>
                    <th>金额</th>
                    <th>渠道</th>
                    <th>取货状态</th>
                    <th>订单状态</th>
                    <th>下单时间</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${orders}" var="order">
                    <tr>
                        <td>${order.orderNo}</td>
                        <td><c:out value="${order.goods.title}"/></td>
                        <td>￥${order.amount}</td>
                        <td>${order.channel}</td>
                        <td>${order.pickupStatusText}</td>
                        <td><span class="status">${order.statusText}</span></td>
                        <td>${order.createTime}</td>
                    </tr>
                </c:forEach>
                <c:if test="${empty orders}">
                    <tr><td colspan="7">暂无订单。</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</main>
</body>
</html>
