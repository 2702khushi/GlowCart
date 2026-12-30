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
    <title>Page problem | GlowCart</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/images/favicon.svg">
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body class="error-page">
<main>
    <a class="logo" href="${ctx}/home">GlowCart</a>
    <c:choose>
        <c:when test="${requestScope['javax.servlet.error.status_code'] == 404}">
            <h1>This page was not found</h1>
            <p>The product or page may have been removed, or the address may be mistyped.</p>
        </c:when>
        <c:otherwise>
            <h1>This page could not be shown</h1>
            <p>Go back and try again. If it keeps happening, check the Tomcat console for the error.</p>
        </c:otherwise>
    </c:choose>
    <a class="button" href="${ctx}/home">Go to the home page</a>
</main>
</body>
</html>
