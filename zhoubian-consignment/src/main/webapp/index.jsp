<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>周边寄售平台</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<header class="topbar">
    <div class="topbar-inner">
        <div class="brand">
            <div class="brand-title">周边寄售平台</div>
            <div class="brand-subtitle">手办 · 吧唧 · 立牌 · 通行证 · 自助寄售</div>
        </div>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/home">首页</a>
            <c:choose>
                <c:when test="${empty sessionScope.loginUser}">
                    <a href="${pageContext.request.contextPath}/login">登录</a>
                    <a href="${pageContext.request.contextPath}/register">注册</a>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/member/publish">发布寄售</a>
                    <a href="${pageContext.request.contextPath}/member/goods">我的寄售</a>
                    <a href="${pageContext.request.contextPath}/member/orders">我的订单</a>
                    <c:if test="${sessionScope.loginUser.admin}">
                        <a href="${pageContext.request.contextPath}/admin/dashboard">管理后台</a>
                    </c:if>
                    <span class="nav-user"><c:out value="${sessionScope.loginUser.realName}"/></span>
                    <a href="${pageContext.request.contextPath}/logout">退出</a>
                </c:otherwise>
            </c:choose>
        </nav>
    </div>
</header>

<main class="page">
    <c:if test="${not empty sessionScope.flash}">
        <div class="flash"><c:out value="${sessionScope.flash}"/></div>
        <c:remove var="flash" scope="session"/>
    </c:if>

    <div class="panel">
        <h1>在售周边</h1>
        <div class="toolbar">
            <form class="search-form" action="${pageContext.request.contextPath}/home" method="get">
                <input name="keyword" type="text" value="${fn:escapeXml(keyword)}" placeholder="搜索标题 / 作品 / 描述">
                <select name="categoryId">
                    <option value="0">全部分类</option>
                    <c:forEach items="${categories}" var="category">
                        <option value="${category.id}" <c:if test="${categoryId == category.id}">selected</c:if>>
                            <c:out value="${category.name}"/>
                        </option>
                    </c:forEach>
                </select>
                <button class="button" type="submit">搜索</button>
            </form>
            <c:if test="${not empty sessionScope.loginUser}">
                <a href="${pageContext.request.contextPath}/member/publish">[ 我要发布寄售 ]</a>
            </c:if>
        </div>

        <div class="table-wrap">
            <table class="data-table">
                <thead>
                <tr>
                    <th>标题</th>
                    <th>作品/IP</th>
                    <th>分类</th>
                    <th>价格</th>
                    <th>卖家</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${goodsList}" var="goods">
                    <tr>
                        <td>
                            <a href="${pageContext.request.contextPath}/goods/detail?id=${goods.id}"><c:out value="${goods.title}"/></a>
                        </td>
                        <td><c:out value="${goods.ipName}"/></td>
                        <td><c:out value="${goods.category.name}"/></td>
                        <td class="price">￥${goods.price}</td>
                        <td>
                            <c:choose>
                                <c:when test="${not empty goods.seller.realName}"><c:out value="${goods.seller.realName}"/></c:when>
                                <c:otherwise><c:out value="${goods.seller.username}"/></c:otherwise>
                            </c:choose>
                        </td>
                        <td><a href="${pageContext.request.contextPath}/goods/detail?id=${goods.id}">查看</a></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty goodsList}">
                    <tr><td colspan="6" class="empty-cell">暂无在售周边。登录后点「发布寄售」即可上架。</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>
</main>
</body>
</html>
