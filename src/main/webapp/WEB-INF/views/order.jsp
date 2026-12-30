<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="common/header.jsp"><jsp:param name="title" value="Order details"/><jsp:param name="active" value="orders"/></jsp:include>

<div class="container section-small">
    <c:choose>
        <c:when test="${param.placed == 'true' and order.status == 'Pending'}">
            <div class="confirmation">
                <h1>Thank you, your order is placed</h1>
                <p>Order #${order.orderId}. Keep &#8377;<fmt:formatNumber value="${order.totalAmount}" pattern="#,##0.00"/> ready in cash for the delivery.</p>
                <a class="button" href="${ctx}/products">Continue shopping</a>
            </div>
        </c:when>
        <c:otherwise>
            <nav class="breadcrumb" aria-label="Breadcrumb"><a href="${ctx}/orders">My orders</a> / <span>Order #${order.orderId}</span></nav>
            <h1>Order #${order.orderId}</h1>
            <p class="muted">Placed on <fmt:formatDate value="${order.orderDate}" pattern="d MMMM yyyy, h:mm a"/></p>
        </c:otherwise>
    </c:choose>

    <%@ include file="common/order-summary.jspf" %>

    <c:if test="${order.cancellableByCustomer}">
        <details class="confirm">
            <summary>Cancel this order</summary>
            <form action="${ctx}/order" method="post">
                <input type="hidden" name="orderId" value="${order.orderId}">
                <p>A cancelled order cannot be opened again.</p>
                <button class="button button-danger" type="submit">Yes, cancel order #${order.orderId}</button>
            </form>
        </details>
    </c:if>
</div>
<jsp:include page="common/footer.jsp"/>
