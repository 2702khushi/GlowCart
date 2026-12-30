<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- Top of every customer page. Parameters: title, active --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${param.title}"/> | GlowCart</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/images/favicon.svg">
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<a class="skip-link" href="#main">Skip to content</a>
<p class="notice-bar">Free delivery on every order. Pay in cash when it arrives.</p>
<header class="site-header">
    <div class="container header-row">
        <%-- The hidden checkbox opens the menu on small screens without JavaScript --%>
        <input class="menu-toggle" type="checkbox" id="menu-toggle" aria-label="Open the menu">
        <label class="menu-button" for="menu-toggle" aria-hidden="true"><span></span></label>

        <nav class="main-nav" aria-label="Main">
            <a href="${ctx}/products" class="${param.active == 'shop' and (empty categoryId or categoryId == 0) ? 'active' : ''}">Shop all</a>
            <c:forEach items="${categories}" var="menuCategory" end="4">
                <a href="${ctx}/products?category=${menuCategory.categoryId}"
                   class="${categoryId == menuCategory.categoryId ? 'active' : ''}"><c:out value="${menuCategory.categoryName}"/></a>
            </c:forEach>
        </nav>

        <a class="logo" href="${ctx}/home">GlowCart</a>

        <div class="header-actions">
            <form class="header-search" action="${ctx}/products" method="get" role="search">
                <input type="search" name="q" maxlength="100" placeholder="Search" aria-label="Search products" value="<c:out value='${q}'/>">
                <button type="submit" aria-label="Search">
                    <svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="11" cy="11" r="6.5"/><path d="M16 16l4.5 4.5"/></svg>
                </button>
            </form>
            <c:choose>
                <c:when test="${not empty sessionScope.user}">
                    <details class="account-menu">
                        <summary><c:out value="${sessionScope.user.firstName}"/></summary>
                        <div class="account-panel">
                            <a href="${ctx}/orders">My orders</a>
                            <a href="${ctx}/wishlist">Wishlist</a>
                            <form action="${ctx}/logout" method="post"><button type="submit">Log out</button></form>
                        </div>
                    </details>
                </c:when>
                <c:otherwise><a class="login-link" href="${ctx}/login">Log in</a></c:otherwise>
            </c:choose>
            <a class="icon-link" href="${ctx}/wishlist" aria-label="Wishlist">
                <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 20s-7.5-4.6-7.5-10.2A4.3 4.3 0 0 1 12 7a4.3 4.3 0 0 1 7.5 2.8C19.500 15.400 12 20 12 20z"/></svg>
                <c:if test="${not empty wishlistIds}"><span class="count">${fn:length(wishlistIds)}</span></c:if>
            </a>
            <a class="icon-link" href="${ctx}/cart" aria-label="Cart">
                <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 8.500h14l-1 11.500H6z"/><path d="M8.500 10.500V8a3.500 3.500 0 0 1 7 0v2.500"/></svg>
                <c:if test="${cartCount > 0}"><span class="count">${cartCount}</span></c:if>
            </a>
        </div>
    </div>
</header>
<%@ include file="messages.jspf" %>
<main id="main">
