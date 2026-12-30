<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="common/header.jsp"><jsp:param name="title" value="My orders"/><jsp:param name="active" value="orders"/></jsp:include>

<div class="container section-small">
    <h1>My orders</h1>
    <c:choose>
        <c:when test="${empty orders}">
            <div class="empty-state">
                <h2>No orders yet</h2>
                <p>Your orders and their delivery status will appear here.</p>
                <a class="button" href="${ctx}/products">Shop products</a>
            </div>
        </c:when>
        <c:otherwise>
            <ul class="order-list">
                <c:forEach items="${orders}" var="order">
                    <li>
                        <div><strong>Order #${order.orderId}</strong><br><span class="muted"><fmt:formatDate value="${order.orderDate}" pattern="d MMM yyyy"/></span></div>
                        <div>${order.itemCount} ${order.itemCount == 1 ? 'item' : 'items'}</div>
                        <div class="price">&#8377;<fmt:formatNumber value="${order.totalAmount}" pattern="#,##0.00"/></div>
                        <div><span class="status status-${fn:toLowerCase(order.status)}">${order.status}</span></div>
                        <a class="button button-small button-outline" href="${ctx}/order?id=${order.orderId}" aria-label="View order ${order.orderId}">View order</a>
                    </li>
                </c:forEach>
            </ul>
        </c:otherwise>
    </c:choose>
</div>
<jsp:include page="common/footer.jsp"/>
