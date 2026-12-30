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
    <title>Database problem | GlowCart</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/images/favicon.svg">
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body class="error-page">
<main>
    <a class="logo" href="${ctx}/home">GlowCart</a>
    <h1>GlowCart cannot use its database</h1>
    <p>Nothing was changed. If you are setting up the project, check these points:</p>
    <ul>
        <li>MySQL is running.</li>
        <li>The script <code>database/glowcart.sql</code> has been run.</li>
        <li>The user name and password in <code>src/main/resources/db.properties</code> are correct. After changing them, build and start the project again.</li>
    </ul>
    <a class="button" href="${ctx}/home">Try again</a>
</main>
</body>
</html>
