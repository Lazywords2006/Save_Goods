<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>订单与出库 - 周边寄售管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<header class="topbar">
    <div class="topbar-inner">
        <div class="brand">
            <div class="brand-title">订单与出库</div>
            <div class="brand-subtitle">线下收银、到店取货、出库核销</div>
        </div>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/admin/dashboard">后台首页</a>
            <a href="${pageContext.request.contextPath}/admin/intake">粗分入库</a>
            <a href="${pageContext.request.contextPath}/admin/categories">分类管理</a>
            <a href="${pageContext.request.contextPath}/admin/settlements">结算管理</a>
            <a href="${pageContext.request.contextPath}/home">前台首页</a>
        </nav>
    </div>
</header>

<main class="page">
    <c:if test="${not empty error}"><div class="alert">${error}</div></c:if>
    <c:if test="${not empty success}"><div class="flash">${success}</div></c:if>

    <section class="panel">
        <h1>线下收银</h1>
        <p>顾客直接拿货到收银台时，店员确认商品归属后完成线下成交，系统会同步下架并生成待结算记录。</p>

        <div class="toolbar">
            <form class="search-form" action="${pageContext.request.contextPath}/admin/orders" method="get">
                <input type="hidden" name="channel" value="${channel}">
                <input type="hidden" name="pickupStatus" value="${pickupStatus}">
                <input name="keyword" type="text" value="${keyword}" placeholder="搜索品名 / IP / 描述">
                <select name="categoryId">
                    <option value="0">全部分类</option>
                    <c:forEach items="${categories}" var="category">
                        <option value="${category.id}" <c:if test="${categoryId == category.id}">selected</c:if>>
                            ${category.name}
                        </option>
                    </c:forEach>
                </select>
                <button class="button" type="submit">查询在售</button>
            </form>
        </div>

        <div class="table-wrap">
            <table class="data-table">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>商品</th>
                    <th>价签姓名</th>
                    <th>分类</th>
                    <th>价格</th>
                    <th>货架区</th>
                    <th>出库凭证</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${saleGoods}" var="goods">
                    <tr>
                        <td>${goods.id}</td>
                        <td>
                            ${goods.title}<br>
                            <span class="muted-text">${goods.ipName}</span>
                        </td>
                        <td>${goods.tagName}</td>
                        <td>${goods.category.name}</td>
                        <td>￥<fmt:formatNumber value="${goods.price}" pattern="0.00" /></td>
                        <td>${goods.location}</td>
                        <td>
                            <form class="stacked-form" id="offline-${goods.id}"
                                  action="${pageContext.request.contextPath}/admin/orders" method="post">
                                <input type="hidden" name="op" value="offlineSale">
                                <input type="hidden" name="goodsId" value="${goods.id}">
                                <input type="hidden" name="channel" value="${channel}">
                                <input type="hidden" name="pickupStatus" value="${pickupStatus}">
                                <input class="table-input" name="outImage" placeholder="出库照片文件名" required>
                                <input class="table-input" name="outOcrText" placeholder="OCR 识别文本">
                            </form>
                        </td>
                        <td>
                            <button class="button button-small" type="submit" form="offline-${goods.id}"
                                    onclick="return confirm('确认该商品线下成交并出库吗？');">线下成交</button>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty saleGoods}">
                    <tr>
                        <td colspan="8" class="empty-cell">暂无在售商品可线下成交。</td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>

    <section class="panel" style="margin-top: 20px;">
        <h1>订单出库核销</h1>
        <p>线上订单付款后仍需到店取货；店员核对价签后填写出库照片文件名，确认后订单变为已出库取货。</p>

        <div class="toolbar">
            <form class="search-form" action="${pageContext.request.contextPath}/admin/orders" method="get">
                <input type="hidden" name="keyword" value="${keyword}">
                <input type="hidden" name="categoryId" value="${categoryId}">
                <select name="channel">
                    <option value="all" <c:if test="${channel == 'all'}">selected</c:if>>全部渠道</option>
                    <option value="online" <c:if test="${channel == 'online'}">selected</c:if>>线上</option>
                    <option value="offline" <c:if test="${channel == 'offline'}">selected</c:if>>线下</option>
                </select>
                <select name="pickupStatus">
                    <option value="all" <c:if test="${pickupStatus == 'all'}">selected</c:if>>全部取货状态</option>
                    <option value="pending" <c:if test="${pickupStatus == 'pending'}">selected</c:if>>待取货</option>
                    <option value="picked" <c:if test="${pickupStatus == 'picked'}">selected</c:if>>已出库</option>
                </select>
                <button class="button" type="submit">筛选订单</button>
            </form>
        </div>

        <div class="table-wrap">
            <table class="data-table">
                <thead>
                <tr>
                    <th>订单号</th>
                    <th>商品</th>
                    <th>买家</th>
                    <th>金额</th>
                    <th>渠道</th>
                    <th>取货状态</th>
                    <th>下单时间</th>
                    <th>出库凭证</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${orders}" var="order">
                    <tr>
                        <td>${order.orderNo}</td>
                        <td>
                            ${order.goods.title}<br>
                            <span class="muted-text">${order.goods.location}</span>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${not empty order.buyer.realName}">${order.buyer.realName}</c:when>
                                <c:otherwise>${order.buyer.username}</c:otherwise>
                            </c:choose>
                        </td>
                        <td>￥<fmt:formatNumber value="${order.amount}" pattern="0.00" /></td>
                        <td>${order.channelText}</td>
                        <td><span class="status">${order.pickupStatusText}</span></td>
                        <td><fmt:formatDate value="${order.createTime}" pattern="yyyy-MM-dd HH:mm" /></td>
                        <td>
                            <c:choose>
                                <c:when test="${order.pickupStatus == 0}">
                                    <form class="stacked-form" id="pickup-${order.id}"
                                          action="${pageContext.request.contextPath}/admin/orders" method="post">
                                        <input type="hidden" name="op" value="pickup">
                                        <input type="hidden" name="orderId" value="${order.id}">
                                        <input type="hidden" name="channel" value="${channel}">
                                        <input type="hidden" name="pickupStatus" value="${pickupStatus}">
                                        <input class="table-input" name="outImage" placeholder="出库照片文件名" required>
                                        <input class="table-input" name="outOcrText" placeholder="OCR 识别文本">
                                    </form>
                                </c:when>
                                <c:otherwise>
                                    ${order.outImage}<br>
                                    <span class="muted-text">
                                        <c:if test="${not empty order.outOcrText}">OCR：${order.outOcrText}<br></c:if>
                                        <fmt:formatDate value="${order.outTime}" pattern="yyyy-MM-dd HH:mm" />
                                        <c:if test="${not empty order.outOperator.realName}">
                                            · ${order.outOperator.realName}
                                        </c:if>
                                    </span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${order.pickupStatus == 0}">
                                    <button class="button button-small" type="submit" form="pickup-${order.id}"
                                            onclick="return confirm('确认该订单已到店取货并出库吗？');">确认出库</button>
                                </c:when>
                                <c:otherwise>-</c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty orders}">
                    <tr>
                        <td colspan="9" class="empty-cell">暂无订单记录。</td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</main>
</body>
</html>
