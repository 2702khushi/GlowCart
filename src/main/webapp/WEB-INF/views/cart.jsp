<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="common/header.jsp"><jsp:param name="title" value="Your cart"/><jsp:param name="active" value="cart"/></jsp:include>

<div class="container section-small">
    <h1>Your cart</h1>
    <c:choose>
        <c:when test="${empty items}">
            <div class="empty-state">
                <h2>Your cart is empty</h2>
                <p>Products you add will wait here until you are ready to check out.</p>
                <a class="button" href="${ctx}/products">Shop products</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="cart-layout">
                <ul class="cart-list">
                    <c:forEach items="${items}" var="item">
                        <c:set var="product" value="${item.product}"/>
                        <li class="cart-item">
                            <img src="${ctx}${product.imageUrl}" alt="" width="120" height="120">
                            <div class="cart-name">
                                <c:choose>
                                    <c:when test="${product.active}"><a href="${ctx}/product?id=${product.productId}"><c:out value="${product.productName}"/></a></c:when>
                                    <c:otherwise><c:out value="${product.productName}"/></c:otherwise>
                                </c:choose>
                                <p class="muted">&#8377;<fmt:formatNumber value="${product.price}" pattern="#,##0.##"/> each</p>
                                <c:choose>
                                    <c:when test="${not product.active}"><p class="field-error">No longer sold. Remove it to continue.</p></c:when>
                                    <c:when test="${not product.inStock}"><p class="field-error">Out of stock. Remove it to continue.</p></c:when>
                                    <c:when test="${not item.available}"><p class="field-error">Only ${product.stock} left. Lower the quantity to continue.</p></c:when>
                                </c:choose>
                            </div>
                            <div class="cart-actions">
                                <c:if test="${product.active and product.inStock}">
                                    <form action="${ctx}/cart" method="post">
                                        <input type="hidden" name="action" value="update">
                                        <input type="hidden" name="productId" value="${product.productId}">
                                        <input type="number" name="quantity" value="${item.quantity}" min="1" max="${product.stock}" required
                                               aria-label="Quantity of <c:out value='${product.productName}'/>">
                                        <button class="button button-small button-outline" type="submit">Update</button>
                                    </form>
                                </c:if>
                                <form action="${ctx}/cart" method="post">
                                    <input type="hidden" name="action" value="remove">
                                    <input type="hidden" name="productId" value="${product.productId}">
                                    <button class="text-button" type="submit" aria-label="Remove <c:out value='${product.productName}'/>">Remove</button>
                                </form>
                            </div>
                            <p class="cart-subtotal">&#8377;<fmt:formatNumber value="${item.subtotal}" pattern="#,##0.##"/></p>
                        </li>
                    </c:forEach>
                </ul>
                <aside class="summary">
                    <h2>Order summary</h2>
                    <dl>
                        <dt>Subtotal</dt><dd>&#8377;<fmt:formatNumber value="${total}" pattern="#,##0.00"/></dd>
                        <dt>Delivery</dt><dd>Free</dd>
                        <dt class="total">Total</dt><dd class="total">&#8377;<fmt:formatNumber value="${total}" pattern="#,##0.00"/></dd>
                    </dl>
                    <c:choose>
                        <c:when test="${canCheckout}"><a class="button button-wide" href="${ctx}/checkout">Check out</a></c:when>
                        <c:otherwise><p class="field-error">Fix the products marked in your cart to check out.</p></c:otherwise>
                    </c:choose>
                    <a class="summary-link" href="${ctx}/products">Continue shopping</a>
                </aside>
            </div>
        </c:otherwise>
    </c:choose>
</div>
<jsp:include page="common/footer.jsp"/>
