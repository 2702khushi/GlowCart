<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="header.jsp"><jsp:param name="title" value="Products"/><jsp:param name="active" value="products"/></jsp:include>

<div class="admin-head">
    <h1>Products</h1>
    <a class="button button-small" href="${ctx}/admin/product-form">Add product</a>
</div>
<form class="search-row" action="${ctx}/admin/products" method="get">
    <input type="search" name="q" maxlength="100" placeholder="Product name" aria-label="Product name" value="<c:out value='${q}'/>">
    <button class="button button-small button-outline" type="submit">Search</button>
    <c:if test="${not empty q}"><a href="${ctx}/admin/products">Show all</a></c:if>
</form>
<section class="panel">
    <c:choose>
        <c:when test="${empty products}"><p>No products found.</p></c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Product</th><th>Category</th><th class="number">Price</th><th class="number">Stock</th><th>In the shop</th><th>Actions</th></tr></thead>
                    <tbody>
                    <c:forEach items="${products}" var="product">
                        <tr class="${product.active ? '' : 'inactive'}">
                            <td><span class="product-cell"><img src="${ctx}${product.imageUrl}" alt="" width="48" height="48" loading="lazy">
                                <span><c:out value="${product.productName}"/><c:if test="${product.featured}"><br><small class="muted">Featured</small></c:if></span></span></td>
                            <td><c:out value="${product.categoryName}"/></td>
                            <td class="number">&#8377;<fmt:formatNumber value="${product.price}" pattern="#,##0.##"/></td>
                            <td class="number">${product.stock}<c:if test="${product.lowStock}"><br><small class="low">Low</small></c:if></td>
                            <td><span class="status ${product.active ? 'status-delivered' : 'status-cancelled'}">${product.active ? 'Active' : 'Hidden'}</span></td>
                            <td class="actions">
                                <a href="${ctx}/admin/product-form?id=${product.productId}" aria-label="Edit <c:out value='${product.productName}'/>">Edit</a>
                                <form action="${ctx}/admin/products" method="post">
                                    <input type="hidden" name="productId" value="${product.productId}">
                                    <input type="hidden" name="action" value="${product.active ? 'deactivate' : 'activate'}">
                                    <button class="text-button" type="submit" aria-label="${product.active ? 'Deactivate' : 'Activate'} <c:out value='${product.productName}'/>">${product.active ? 'Deactivate' : 'Activate'}</button>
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
<p class="hint">Deactivating hides a product from customers but keeps it in old orders. You can activate it again at any time.</p>
<jsp:include page="footer.jsp"/>
