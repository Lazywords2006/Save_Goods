<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>入库认领 - 周边寄售管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<header class="topbar">
    <div class="topbar-inner">
        <div class="brand">
            <div class="brand-title">入库认领</div>
            <div class="brand-subtitle">核对 OCR/价签信息，补全后上架</div>
        </div>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/member/pending">返回待认领</a>
            <a href="${pageContext.request.contextPath}/home">首页</a>
        </nav>
    </div>
</header>

<main class="page">
    <section class="panel">
        <h1>认领商品 #${goods.id}</h1>
        <p>当前实训版将 OCR 识别结果视为表单初值，会员人工确认后提交。</p>
        <c:if test="${not empty error}"><div class="alert">${error}</div></c:if>
        <form class="form" action="${pageContext.request.contextPath}/member/claim" method="post">
            <input type="hidden" name="id" value="${goods.id}">
            <input type="hidden" name="image" value="${formGoods.image}">
            <div class="summary-grid">
                <div class="field">
                    <label>品名</label>
                    <input name="title" value="${formGoods.title}" required>
                </div>
                <div class="field">
                    <label>价签姓名</label>
                    <input name="tagName" value="${formGoods.tagName}">
                </div>
                <div class="field">
                    <label>作品 / IP</label>
                    <input name="ipName" value="${formGoods.ipName}">
                </div>
                <div class="field">
                    <label>分类</label>
                    <select name="categoryId" required>
                        <c:forEach items="${categories}" var="category">
                            <option value="${category.id}" <c:if test="${formGoods.category.id == category.id}">selected</c:if>>
                                ${category.name}
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="field">
                    <label>价格</label>
                    <input name="price" value="${formGoods.price}" required>
                </div>
                <div class="field">
                    <label>佣金比例</label>
                    <input name="commissionRate" value="${formGoods.commissionRate}">
                </div>
                <div class="field">
                    <label>品相</label>
                    <input name="quality" value="${formGoods.quality}">
                </div>
                <div class="field">
                    <label>图片文件</label>
                    <input value="${formGoods.image}" disabled>
                </div>
                <div class="field">
                    <label>货架区</label>
                    <input name="location" value="${formGoods.location}" required>
                </div>
            </div>
            <div class="field">
                <label>描述</label>
                <textarea name="description">${formGoods.description}</textarea>
            </div>
            <div class="actions">
                <button class="button" type="submit">确认认领并上架</button>
            </div>
        </form>
    </section>
</main>
</body>
</html>
