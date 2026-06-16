<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>登录 - 周边寄售平台</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<main class="page">
    <section class="panel panel-narrow">
        <h1>账号登录</h1>
        <p>会员和管理员共用一个登录入口。</p>
        <c:if test="${not empty error}">
            <div class="alert"><c:out value="${error}"/></div>
        </c:if>
        <form class="form" action="${pageContext.request.contextPath}/login" method="post">
            <div class="field">
                <label for="username">用户名</label>
                <input id="username" name="username" type="text" value="${fn:escapeXml(username)}" autocomplete="username" required>
            </div>
            <div class="field">
                <label for="password">密码</label>
                <input id="password" name="password" type="password" autocomplete="current-password" required>
            </div>
            <div class="actions">
                <button class="button" type="submit">登录</button>
                <a class="button button-secondary" href="${pageContext.request.contextPath}/register">注册账号</a>
            </div>
        </form>
        <p style="margin-top: 18px;">测试账号：管理员 <strong>admin / admin123</strong>，会员 <strong>user1 / 123456</strong></p>
    </section>
</main>
</body>
</html>
