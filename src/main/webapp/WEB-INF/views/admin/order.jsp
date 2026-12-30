<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="header.jsp"><jsp:param name="title" value="Order details"/><jsp:param name="active" value="orders"/></jsp:include>

<nav class="breadcrumb" aria-label="Breadcrumb"><a href="${ctx}/admin/orders">Orders</a> / <span>Order #${order.orderId}</span></nav>
<div class="admin-head">
    <div>
        <h1>Order #${order.orderId}</h1>
        <p class="muted">Placed on <fmt:formatDate value="${order.orderDate}" pattern="d MMMM yyyy, h:mm a"/> by <c:out value="${order.email}"/></p>
    </div>
    <span class="status status-${fn:toLowerCase(order.status)}">${order.status}</span>
</div>

<c:choose>
    <c:when test="${not empty order.nextStatuses}">
        <form class="panel status-form" action="${ctx}/admin/order" method="post">
            <input type="hidden" name="orderId" value="${order.orderId}">
            <label for="status">Change status to</label>
            <select id="status" name="status">
                <c:forEach items="${order.nextStatuses}" var="next"><option>${next}</option></c:forEach>
            </select>
            <button class="button button-small" type="submit">Update status</button>
            <p class="hint">Cancelling returns the products to stock. Delivered and Cancelled are final.</p>
        </form>
    </c:when>
    <c:otherwise><p class="hint">This order is ${fn:toLowerCase(order.status)}, so its status can no longer change.</p></c:otherwise>
</c:choose>

<%@ include file="../common/order-summary.jspf" %>
<jsp:include page="footer.jsp"/>
