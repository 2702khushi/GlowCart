<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="header.jsp"><jsp:param name="title" value="Stock"/><jsp:param name="active" value="stock"/></jsp:include>

<div class="admin-head"><h1>Stock</h1></div>
<nav class="tabs" aria-label="Stock filter">
    <a href="${ctx}/admin/stock" class="${onlyLowStock ? '' : 'active'}">All products</a>
    <a href="${ctx}/admin/stock?show=low" class="${onlyLowStock ? 'active' : ''}">Low stock</a>
</nav>
<section class="panel">
    <c:choose>
        <c:when test="${empty products}"><p>Every product is above its low-stock limit.</p></c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Product</th><th>Level</th><th class="number">Alert limit</th><th>Quantity in stock</th></tr></thead>
                    <tbody>
                    <c:forEach items="${products}" var="product">
                        <tr>
                            <td><span class="product-cell"><img src="${ctx}${product.imageUrl}" alt="" width="48" height="48" loading="lazy"><c:out value="${product.productName}"/></span></td>
                            <td><c:choose>
                                <c:when test="${not product.inStock}"><span class="status status-cancelled">Out of stock</span></c:when>
                                <c:when test="${product.lowStock}"><span class="status status-pending">Low</span></c:when>
                                <c:otherwise><span class="status status-delivered">Good</span></c:otherwise>
                            </c:choose></td>
                            <td class="number">${product.lowStockLimit}</td>
                            <td>
                                <form class="stock-form" action="${ctx}/admin/stock" method="post">
                                    <input type="hidden" name="productId" value="${product.productId}">
                                    <input type="hidden" name="oldStock" value="${product.stock}">
                                    <input type="hidden" name="show" value="${onlyLowStock ? 'low' : 'all'}">
                                    <input type="number" name="newStock" min="0" max="10000" required value="${product.stock}" aria-label="Stock of <c:out value='${product.productName}'/>">
                                    <button class="button button-small button-outline" type="submit">Save</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>
<jsp:include page="footer.jsp"/>
