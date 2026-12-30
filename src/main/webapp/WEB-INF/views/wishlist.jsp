<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="common/header.jsp"><jsp:param name="title" value="Wishlist"/><jsp:param name="active" value="wishlist"/></jsp:include>

<div class="container section-small">
    <h1>Wishlist</h1>
    <c:choose>
        <c:when test="${empty products}">
            <div class="empty-state">
                <h2>Nothing saved yet</h2>
                <p>Press the heart on any product to keep it here.</p>
                <a class="button" href="${ctx}/products">Shop products</a>
            </div>
        </c:when>
        <c:otherwise>
            <p class="muted">Press the heart again to remove a product.</p>
            <div class="product-grid">
                <c:forEach items="${products}" var="product"><%@ include file="common/product-card.jspf" %></c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>
<jsp:include page="common/footer.jsp"/>
