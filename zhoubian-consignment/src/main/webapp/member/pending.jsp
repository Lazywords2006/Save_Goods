<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>待认领商品 - 周边寄售管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<header class="topbar">
    <div class="topbar-inner">
        <div class="brand">
            <div class="brand-title">待认领列表</div>
            <div class="brand-subtitle">按价签姓名、图片和货架区确认自己的商品</div>
        </div>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/home">首页</a>
            <a href="${pageContext.request.contextPath}/member/goods">我的寄售</a>
            <a href="${pageContext.request.contextPath}/member/orders">我的订单</a>
        </nav>
    </div>
</header>

<main class="page">
    <section class="panel">
        <h1>可认领商品</h1>
        <p>OCR 接入前，先由会员人工核对价签信息并补全表单。</p>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>品名</th>
                    <th>价签姓名</th>
                    <th>分类</th>
                    <th>价格</th>
                    <th>货架区</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${pendingGoods}" var="goods">
                    <tr>
                        <td>${goods.id}</td>
                        <td>${goods.title}</td>
                        <td>${goods.tagName}</td>
                        <td>${goods.category.name}</td>
                        <td>￥${goods.price}</td>
                        <td>${goods.location}</td>
                        <td><a class="button button-secondary" href="${pageContext.request.contextPath}/member/claim?id=${goods.id}">认领</a></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty pendingGoods}">
                    <tr><td colspan="7">暂无待认领商品。</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</main>
</body>
</html>
