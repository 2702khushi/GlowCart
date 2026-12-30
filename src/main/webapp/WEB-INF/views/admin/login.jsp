<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Admin login | GlowCart</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/images/favicon.svg">
    <link rel="stylesheet" href="${ctx}/css/style.css">
    <link rel="stylesheet" href="${ctx}/css/admin.css">
</head>
<body class="admin-login">
<%@ include file="../common/messages.jspf" %>
<img class="login-image" src="${ctx}/images/categories/haircare.jpg" alt="" width="880" height="1100">
<main>
    <a class="logo" href="${ctx}/home">GlowCart</a>
    <h1>Admin login</h1>
    <c:if test="${not empty loginError}"><p class="form-error" role="alert"><c:out value="${loginError}"/></p></c:if>
    <form action="${ctx}/admin/login" method="post">
        <div class="field">
            <label for="username">Username</label>
            <input id="username" type="text" name="username" autocomplete="username" required value="<c:out value='${param.username}'/>">
        </div>
        <div class="field">
            <label for="password">Password</label>
            <input id="password" type="password" name="password" autocomplete="current-password" required>
        </div>
        <button class="button button-wide" type="submit">Log in</button>
    </form>
    <p><a href="${ctx}/home">Back to the store</a></p>
</main>
</body>
</html>
