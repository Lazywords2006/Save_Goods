<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>发布寄售 - 周边寄售平台</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<header class="topbar">
    <div class="topbar-inner">
        <div class="brand">
            <div class="brand-title">发布寄售</div>
            <div class="brand-subtitle">周边寄售平台</div>
        </div>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/home">首页</a>
            <a href="${pageContext.request.contextPath}/member/goods">我的寄售</a>
            <a href="${pageContext.request.contextPath}/member/orders">我的订单</a>
        </nav>
    </div>
</header>

<main class="page">
    <div class="panel">
        <h1>发布周边寄售</h1>
        <p>填写信息并上传截图，提交后直接上架在售。佣金比例由平台统一收取。</p>
        <c:if test="${not empty error}"><div class="alert"><c:out value="${error}"/></div></c:if>
        <form class="form" action="${pageContext.request.contextPath}/member/publish" method="post"
              enctype="multipart/form-data">
            <div class="summary-grid">
                <div class="field">
                    <label>标题</label>
                    <input name="title" value="${fn:escapeXml(formGoods.title)}" placeholder="例如：原神 胡桃 手办 全新未拆" required>
                </div>
                <div class="field">
                    <label>价签姓名</label>
                    <input name="tagName" value="${fn:escapeXml(formGoods.tagName)}" placeholder="例如：小明 / A12">
                </div>
                <div class="field">
                    <label>作品 / IP</label>
                    <input name="ipName" value="${fn:escapeXml(formGoods.ipName)}" placeholder="例如：明日方舟 / 原神 / 初音未来">
                </div>
                <div class="field">
                    <label>分类</label>
                    <select name="categoryId" required>
                        <option value="">请选择</option>
                        <c:forEach items="${categories}" var="category">
                            <option value="${category.id}" <c:if test="${formGoods.category.id == category.id}">selected</c:if>>
                                <c:out value="${category.name}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="field">
                    <label>价格（元）</label>
                    <input name="price" value="${fn:escapeXml(formGoods.price)}" placeholder="例如：128" required>
                </div>
                <div class="field">
                    <label>品相</label>
                    <input name="quality" value="${fn:escapeXml(formGoods.quality)}" placeholder="例如：全新未拆 / 已拆 / 微瑕">
                </div>
                <div class="field">
                    <label>商品截图</label>
                    <input type="file" name="image" accept="image/*">
                </div>
                <div class="field">
                    <label>货架 / 存放位（可选）</label>
                    <input name="location" value="${fn:escapeXml(formGoods.location)}" placeholder="线下取货货架位，可留空">
                </div>
            </div>
            <div class="field">
                <label>详细描述</label>
                <textarea name="description"><c:out value="${formGoods.description}"/></textarea>
            </div>
            <div class="actions">
                <button class="button" type="submit">发布上架</button>
                <a class="button button-secondary" href="${pageContext.request.contextPath}/member/goods">我的寄售</a>
            </div>
        </form>
    </div>
</main>
</body>
</html>
