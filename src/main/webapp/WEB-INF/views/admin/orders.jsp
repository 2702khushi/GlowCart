<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="header.jsp"><jsp:param name="title" value="Orders"/><jsp:param name="active" value="orders"/></jsp:include>

<div class="admin-head"><h1>Orders</h1></div>
<nav class="tabs" aria-label="Order status">
    <a href="${ctx}/admin/orders" class="${empty status ? 'active' : ''}">All</a>
    <c:forEach items="${statuses}" var="item">
        <a href="${ctx}/admin/orders?status=${item}" class="${status == item ? 'active' : ''}">${item}</a>
    </c:forEach>
</nav>
<section class="panel">
    <c:choose>
        <c:when test="${empty orders}"><p>No orders ${empty status ? 'yet' : 'with this status'}.</p></c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Order</th><th>Date</th><th>Customer</th><th class="number">Items</th><th class="number">Total</th><th>Status</th><th>Action</th></tr></thead>
                    <tbody>
                    <c:forEach items="${orders}" var="order">
                        <tr>
                            <td>#${order.orderId}</td>
                            <td><fmt:formatDate value="${order.orderDate}" pattern="d MMM yyyy, h:mm a"/></td>
                            <td><c:out value="${order.customerName}"/><br><small class="muted"><c:out value="${order.email}"/></small></td>
                            <td class="number">${order.itemCount}</td>
                            <td class="number">&#8377;<fmt:formatNumber value="${order.totalAmount}" pattern="#,##0.00"/></td>
                            <td><span class="status status-${fn:toLowerCase(order.status)}">${order.status}</span></td>
                            <td><a href="${ctx}/admin/order?id=${order.orderId}" aria-label="View order ${order.orderId}">View</a></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>
<jsp:include page="footer.jsp"/>
