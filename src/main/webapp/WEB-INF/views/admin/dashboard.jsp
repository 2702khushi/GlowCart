<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="header.jsp"><jsp:param name="title" value="Dashboard"/><jsp:param name="active" value="dashboard"/></jsp:include>

<div class="admin-head">
    <h1>Dashboard</h1>
    <a class="button button-small" href="${ctx}/admin/product-form">Add product</a>
</div>

<div class="stat-grid">
    <div class="stat stat-main">
        <span>Sales, not counting cancelled orders</span>
        <strong>&#8377;<fmt:formatNumber value="${stats.sales}" pattern="#,##0"/></strong>
    </div>
    <a class="stat" href="${ctx}/admin/orders"><span>Orders</span><strong>${stats.orders}</strong></a>
    <a class="stat" href="${ctx}/admin/orders?status=Pending"><span>Waiting to be confirmed</span><strong>${stats.pendingOrders}</strong></a>
    <a class="stat" href="${ctx}/admin/products"><span>Products in the shop</span><strong>${stats.products}</strong></a>
    <div class="stat"><span>Customers</span><strong>${stats.customers}</strong></div>
</div>

<section class="panel alert-panel ${empty lowStock ? 'all-good' : ''}">
    <div class="panel-head">
        <h2>Low-stock alerts <c:if test="${not empty lowStock}"><span class="count">${stats.lowStockProducts}</span></c:if></h2>
        <c:if test="${not empty lowStock}"><a href="${ctx}/admin/stock?show=low">Update stock</a></c:if>
    </div>
    <c:choose>
        <c:when test="${empty lowStock}"><p>Every product is above its low-stock limit.</p></c:when>
        <c:otherwise>
            <ul class="alert-list">
                <c:forEach items="${lowStock}" var="product" end="5">
                    <li><img src="${ctx}${product.imageUrl}" alt="" width="52" height="52">
                        <span><c:out value="${product.productName}"/><br>
                            <strong>${product.inStock ? product.stock : 'None'} left</strong> <small class="muted">(limit ${product.lowStockLimit})</small></span></li>
                </c:forEach>
            </ul>
        </c:otherwise>
    </c:choose>
</section>

<div class="admin-columns">
    <section class="panel">
        <h2>Sales in the last 7 days</h2>
        <ol class="day-chart">
            <c:forEach items="${salesByDay}" var="bar">
                <li><span class="bar-value"><c:if test="${bar.value > 0}">&#8377;<fmt:formatNumber value="${bar.value}" pattern="#,##0"/></c:if><c:if test="${bar.value == 0}">0</c:if></span>
                    <span class="bar-space"><span class="bar" style="height: ${bar.percent}%"></span></span>
                    <span class="bar-label">${bar.label}</span></li>
            </c:forEach>
        </ol>
    </section>
    <section class="panel">
        <h2>Orders by status</h2>
        <ul class="status-chart">
            <c:forEach items="${ordersByStatus}" var="bar">
                <li><a href="${ctx}/admin/orders?status=${bar.label}">${bar.label}</a>
                    <span class="bar-track"><span class="bar" style="width: ${bar.percent}%"></span></span>
                    <span><fmt:formatNumber value="${bar.value}" pattern="0"/></span></li>
            </c:forEach>
        </ul>
    </section>
</div>

<div class="admin-columns">
    <section class="panel">
        <div class="panel-head"><h2>Recent orders</h2><a href="${ctx}/admin/orders">View all orders</a></div>
        <c:choose>
            <c:when test="${empty recentOrders}"><p>No orders yet.</p></c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table>
                        <thead><tr><th>Order</th><th>Customer</th><th class="number">Total</th><th>Status</th></tr></thead>
                        <tbody>
                        <c:forEach items="${recentOrders}" var="order">
                            <tr><td><a href="${ctx}/admin/order?id=${order.orderId}">#${order.orderId}</a></td>
                                <td><c:out value="${order.customerName}"/></td>
                                <td class="number">&#8377;<fmt:formatNumber value="${order.totalAmount}" pattern="#,##0"/></td>
                                <td><span class="status status-${fn:toLowerCase(order.status)}">${order.status}</span></td></tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
    <section class="panel">
        <h2>Best sellers</h2>
        <c:choose>
            <c:when test="${empty bestSellers}"><p>Best sellers appear after the first order.</p></c:when>
            <c:otherwise>
                <ul class="mini-list">
                    <c:forEach items="${bestSellers}" var="product">
                        <li><img src="${ctx}${product.imageUrl}" alt="" width="44" height="44">
                            <span><c:out value="${product.productName}"/></span><span>${product.unitsSold} sold</span></li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </section>
</div>
<jsp:include page="footer.jsp"/>
