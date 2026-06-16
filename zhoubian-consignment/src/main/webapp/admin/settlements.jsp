<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>结算管理 - 周边寄售平台</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<header class="topbar">
    <div class="topbar-inner">
        <div class="brand">
            <div class="brand-title">结算管理</div>
            <div class="brand-subtitle">查看订单分账，确认卖家到账</div>
        </div>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/admin/dashboard">后台首页</a>
            <a href="${pageContext.request.contextPath}/admin/categories">分类管理</a>
            <a href="${pageContext.request.contextPath}/admin/orders">订单出库</a>
            <a href="${pageContext.request.contextPath}/home">前台首页</a>
        </nav>
    </div>
</header>

<main class="page">
    <section class="panel">
        <h1>结算列表</h1>
        <p>会员下单后会生成待结算记录，管理员确认后系统把实收金额加入卖家余额。</p>
        <c:if test="${not empty error}"><div class="alert"><c:out value="${error}"/></div></c:if>
        <c:if test="${not empty success}"><div class="flash"><c:out value="${success}"/></div></c:if>

        <div class="toolbar">
            <div class="filter-tabs">
                <a class="${status == 'all' ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/admin/settlements?status=all">全部</a>
                <a class="${status == 'pending' ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/admin/settlements?status=pending">待结算</a>
                <a class="${status == 'settled' ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/admin/settlements?status=settled">已结算</a>
            </div>
        </div>

        <div class="table-wrap">
            <table class="data-table">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>订单号</th>
                    <th>商品</th>
                    <th>卖家</th>
                    <th>订单金额</th>
                    <th>平台佣金</th>
                    <th>应结金额</th>
                    <th>状态</th>
                    <th>创建时间</th>
                    <th>结算时间</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${settlements}" var="settlement">
                    <tr>
                        <td>${settlement.id}</td>
                        <td><c:out value="${settlement.order.orderNo}"/></td>
                        <td><c:out value="${settlement.goods.title}"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${not empty settlement.seller.realName}">
                                    <c:out value="${settlement.seller.realName}"/>
                                </c:when>
                                <c:otherwise><c:out value="${settlement.seller.username}"/></c:otherwise>
                            </c:choose>
                        </td>
                        <td>￥<fmt:formatNumber value="${settlement.amount}" pattern="0.00" /></td>
                        <td>￥<fmt:formatNumber value="${settlement.commission}" pattern="0.00" /></td>
                        <td>￥<fmt:formatNumber value="${settlement.actual}" pattern="0.00" /></td>
                        <td><span class="status">${settlement.statusText}</span></td>
                        <td><fmt:formatDate value="${settlement.createTime}" pattern="yyyy-MM-dd HH:mm" /></td>
                        <td>
                            <c:if test="${not empty settlement.settleTime}">
                                <fmt:formatDate value="${settlement.settleTime}" pattern="yyyy-MM-dd HH:mm" />
                            </c:if>
                            <c:if test="${empty settlement.settleTime}">-</c:if>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${settlement.status == 0}">
                                    <form class="inline-form" action="${pageContext.request.contextPath}/admin/settlements"
                                          method="post" onsubmit="return confirm('确认给卖家结算这笔订单吗？');">
                                        <input type="hidden" name="op" value="settle">
                                        <input type="hidden" name="id" value="${settlement.id}">
                                        <input type="hidden" name="status" value="${status}">
                                        <button class="button button-small" type="submit">确认结算</button>
                                    </form>
                                </c:when>
                                <c:otherwise>-</c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty settlements}">
                    <tr>
                        <td colspan="11" class="empty-cell">暂无结算记录。完成一次下单后，这里会出现待结算数据。</td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</main>
</body>
</html>
