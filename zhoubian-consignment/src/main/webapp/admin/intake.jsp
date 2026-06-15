<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>粗分入库 - 周边寄售管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<header class="topbar">
    <div class="topbar-inner">
        <div class="brand">
            <div class="brand-title">粗分入库</div>
            <div class="brand-subtitle">店员拍照、归类、建立待认领记录</div>
        </div>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/admin/dashboard">后台首页</a>
            <a href="${pageContext.request.contextPath}/admin/categories">分类管理</a>
            <a href="${pageContext.request.contextPath}/admin/orders">订单出库</a>
            <a href="${pageContext.request.contextPath}/admin/settlements">结算管理</a>
            <a href="${pageContext.request.contextPath}/home">前台首页</a>
        </nav>
    </div>
</header>

<main class="page">
    <section class="panel">
        <h1>建立待认领商品</h1>
        <p>实训版先记录图片文件名，后续可替换为 Servlet 3.0 图片上传。</p>
        <c:if test="${not empty error}"><div class="alert">${error}</div></c:if>
        <c:if test="${not empty success}"><div class="flash">${success}</div></c:if>
        <form class="form" action="${pageContext.request.contextPath}/admin/intake" method="post">
            <div class="summary-grid">
                <div class="field">
                    <label>品名</label>
                    <input name="title" value="${formGoods.title}" required>
                </div>
                <div class="field">
                    <label>价签姓名</label>
                    <input name="tagName" value="${formGoods.tagName}" placeholder="手写价签上的寄售人">
                </div>
                <div class="field">
                    <label>作品 / IP</label>
                    <input name="ipName" value="${formGoods.ipName}">
                </div>
                <div class="field">
                    <label>分类</label>
                    <select name="categoryId" required>
                        <option value="">请选择</option>
                        <c:forEach items="${categories}" var="category">
                            <option value="${category.id}">${category.name}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="field">
                    <label>价格</label>
                    <input name="price" value="${formGoods.price}" required>
                </div>
                <div class="field">
                    <label>佣金比例</label>
                    <input name="commissionRate" value="0.10">
                </div>
                <div class="field">
                    <label>品相</label>
                    <input name="quality" value="${formGoods.quality}">
                </div>
                <div class="field">
                    <label>图片文件名</label>
                    <input name="image" value="${formGoods.image}" placeholder="例如 tag-001.jpg">
                </div>
                <div class="field">
                    <label>货架区</label>
                    <input name="location" value="${formGoods.location}" placeholder="例如 吧唧区-A架-1层" required>
                </div>
            </div>
            <div class="field">
                <label>描述</label>
                <textarea name="description">${formGoods.description}</textarea>
            </div>
            <div class="actions">
                <button class="button" type="submit">保存为待认领</button>
            </div>
        </form>
    </section>

    <section class="panel" style="margin-top: 20px;">
        <h1>当前待认领商品</h1>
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
                    <th>状态</th>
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
                        <td><span class="status">${goods.statusText}</span></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </section>
</main>
</body>
</html>
