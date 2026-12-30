<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<%-- Top and side menu of every admin page. Parameters: title, active --%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${param.title}"/> | GlowCart admin</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/images/favicon.svg">
    <link rel="stylesheet" href="${ctx}/css/style.css">
    <link rel="stylesheet" href="${ctx}/css/admin.css">
</head>
<body class="admin">
<a class="skip-link" href="#main">Skip to content</a>
<aside class="side-menu">
    <a class="logo" href="${ctx}/admin/dashboard">GlowCart <small>admin</small></a>
    <nav aria-label="Admin">
        <a href="${ctx}/admin/dashboard" class="${param.active == 'dashboard' ? 'active' : ''}">Dashboard</a>
        <a href="${ctx}/admin/orders" class="${param.active == 'orders' ? 'active' : ''}">Orders</a>
        <a href="${ctx}/admin/products" class="${param.active == 'products' ? 'active' : ''}">Products</a>
        <a href="${ctx}/admin/stock" class="${param.active == 'stock' ? 'active' : ''}">Stock</a>
        <a href="${ctx}/admin/categories" class="${param.active == 'categories' ? 'active' : ''}">Categories</a>
    </nav>
    <div class="side-foot">
        <p><c:out value="${sessionScope.admin.fullName}"/></p>
        <a href="${ctx}/home">View store</a>
        <form action="${ctx}/admin/logout" method="post"><button type="submit">Log out</button></form>
    </div>
</aside>
<%@ include file="../common/messages.jspf" %>
<main id="main" class="admin-main">
