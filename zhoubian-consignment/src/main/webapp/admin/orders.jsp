<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>订单与出库 - 周边寄售平台</title>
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
            <a href="${pageContext.request.contextPath}/admin/categories">分类管理</a>
            <a href="${pageContext.request.contextPath}/admin/settlements">结算管理</a>
            <a href="${pageContext.request.contextPath}/home">前台首页</a>
        </nav>
    </div>
</header>

<main class="page">
    <c:if test="${not empty error}"><div class="alert"><c:out value="${error}"/></div></c:if>
    <c:if test="${not empty success}"><div class="flash"><c:out value="${success}"/></div></c:if>

    <section class="panel">
        <h1>线下收银</h1>
        <p>顾客直接拿货到收银台时，店员上传手写价签照片，系统 OCR 识别后完成线下成交，同步下架并生成待结算记录。</p>

        <div class="toolbar">
            <form class="search-form" action="${pageContext.request.contextPath}/admin/orders" method="get">
                <input type="hidden" name="channel" value="${channel}">
                <input type="hidden" name="pickupStatus" value="${pickupStatus}">
                <input name="keyword" type="text" value="${fn:escapeXml(keyword)}" placeholder="搜索品名 / IP / 描述">
                <select name="categoryId">
                    <option value="0">全部分类</option>
                    <c:forEach items="${categories}" var="category">
                        <option value="${category.id}" <c:if test="${categoryId == category.id}">selected</c:if>>
                            <c:out value="${category.name}"/>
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
                            <c:out value="${goods.title}"/><br>
                            <span class="muted-text"><c:out value="${goods.ipName}"/></span>
                        </td>
                        <td><c:out value="${goods.tagName}"/></td>
                        <td><c:out value="${goods.category.name}"/></td>
                        <td>￥<fmt:formatNumber value="${goods.price}" pattern="0.00" /></td>
                        <td><c:out value="${goods.location}"/></td>
                        <td>
                            <form class="stacked-form" id="offline-${goods.id}"
                                  action="${pageContext.request.contextPath}/admin/orders" method="post"
                                  enctype="multipart/form-data">
                                <input type="hidden" name="op" value="offlineSale">
                                <input type="hidden" name="goodsId" value="${goods.id}">
                                <input type="hidden" name="channel" value="${channel}">
                                <input type="hidden" name="pickupStatus" value="${pickupStatus}">
                                <input class="table-input" type="file" name="outImage" accept="image/*" required>
                                <input class="table-input" name="outOcrText" placeholder="OCR文本（留空自动识别）">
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
        <p>线上订单付款后仍需到店取货；店员上传手写价签照片，系统 OCR 识别后确认出库，订单变为已出库取货。</p>

        <div class="toolbar">
            <form class="search-form" action="${pageContext.request.contextPath}/admin/orders" method="get">
                <input type="hidden" name="keyword" value="${fn:escapeXml(keyword)}">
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
                        <td><c:out value="${order.orderNo}"/></td>
                        <td>
                            <c:out value="${order.goods.title}"/><br>
                            <span class="muted-text"><c:out value="${order.goods.location}"/></span>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${not empty order.buyer.realName}"><c:out value="${order.buyer.realName}"/></c:when>
                                <c:otherwise><c:out value="${order.buyer.username}"/></c:otherwise>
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
                                          action="${pageContext.request.contextPath}/admin/orders" method="post"
                                          enctype="multipart/form-data">
                                        <input type="hidden" name="op" value="pickup">
                                        <input type="hidden" name="orderId" value="${order.id}">
                                        <input type="hidden" name="channel" value="${channel}">
                                        <input type="hidden" name="pickupStatus" value="${pickupStatus}">
                                        <input class="table-input" type="file" name="outImage" accept="image/*" required>
                                        <input class="table-input" name="outOcrText" placeholder="OCR文本（留空自动识别）">
                                    </form>
                                </c:when>
                                <c:otherwise>
                                    <c:if test="${not empty order.outImage}">
                                        <a href="${pageContext.request.contextPath}/image/${fn:escapeXml(order.outImage)}" target="_blank">
                                            <img src="${pageContext.request.contextPath}/image/${fn:escapeXml(order.outImage)}"
                                                 alt="出库照片" style="width:64px;height:64px;object-fit:cover;border-radius:6px;">
                                        </a><br>
                                    </c:if>
                                    <span class="muted-text">
                                        <c:if test="${not empty order.outOcrText}">OCR：<c:out value="${order.outOcrText}"/><br></c:if>
                                        <fmt:formatDate value="${order.outTime}" pattern="yyyy-MM-dd HH:mm" />
                                        <c:if test="${not empty order.outOperator.realName}">
                                            · <c:out value="${order.outOperator.realName}"/>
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
