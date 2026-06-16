<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>注册 - 周边寄售平台</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<main class="page">
    <section class="panel panel-narrow">
        <h1>会员注册</h1>
        <p>注册后可以作为寄售者或买家使用系统。</p>
        <c:if test="${not empty error}">
            <div class="alert"><c:out value="${error}"/></div>
        </c:if>
        <form class="form" action="${pageContext.request.contextPath}/register" method="post">
            <div class="field">
                <label for="username">用户名</label>
                <input id="username" name="username" type="text" value="${fn:escapeXml(formUser.username)}" autocomplete="username" required>
            </div>
            <div class="field">
                <label for="password">密码</label>
                <input id="password" name="password" type="password" autocomplete="new-password" minlength="6" required>
            </div>
            <div class="field">
                <label for="realName">昵称 / 姓名</label>
                <input id="realName" name="realName" type="text" value="${fn:escapeXml(formUser.realName)}" required>
            </div>
            <div class="field">
                <label for="phone">联系电话</label>
                <input id="phone" name="phone" type="text" value="${fn:escapeXml(formUser.phone)}">
            </div>
            <div class="actions">
                <button class="button" type="submit">注册并登录</button>
                <a class="button button-secondary" href="${pageContext.request.contextPath}/login">返回登录</a>
            </div>
        </form>
    </section>
</main>
</body>
</html>
