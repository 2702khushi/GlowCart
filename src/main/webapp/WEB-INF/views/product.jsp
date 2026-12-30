<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="common/header.jsp"><jsp:param name="title" value="${product.productName}"/></jsp:include>

<div class="container section-small">
    <nav class="breadcrumb" aria-label="Breadcrumb">
        <a href="${ctx}/products">Shop</a> /
        <a href="${ctx}/products?category=${product.categoryId}"><c:out value="${product.categoryName}"/></a> /
        <span><c:out value="${product.productName}"/></span>
    </nav>

    <div class="product-detail">
        <img class="detail-image" src="${ctx}${product.imageUrl}" alt="<c:out value='${product.productName}'/>" width="880" height="1100">
        <div class="detail-info">
            <h1><c:out value="${product.productName}"/></h1>
            <p class="rating">
                <c:choose>
                    <c:when test="${product.ratingCount > 0}"><span class="star" aria-hidden="true">&#9733;</span> ${product.rating} out of 5
                        <span class="muted">(${product.ratingCount} demo ratings)</span></c:when>
                    <c:otherwise><span class="muted">No ratings yet</span></c:otherwise>
                </c:choose>
            </p>
            <p class="detail-price">&#8377;<fmt:formatNumber value="${product.price}" pattern="#,##0.##"/></p>
            <p class="detail-description"><c:out value="${product.description}"/></p>

            <h2 class="small-heading">Suitable skin types</h2>
            <ul class="pill-list">
                <c:forEach items="${product.skinTypes}" var="type">
                    <li><a href="${ctx}/products?skin=${type}">${type}</a></li>
                </c:forEach>
            </ul>

            <c:choose>
                <c:when test="${not product.inStock}"><p class="stock-line out">Out of stock. Save it to your wishlist to find it later.</p></c:when>
                <c:when test="${product.lowStock}"><p class="stock-line low">Only ${product.stock} left in stock</p></c:when>
                <c:otherwise><p class="stock-line">In stock</p></c:otherwise>
            </c:choose>

            <div class="buy-row">
                <c:if test="${product.inStock}">
                    <form class="buy-form" action="${ctx}/cart" method="post">
                        <input type="hidden" name="action" value="add">
                        <input type="hidden" name="productId" value="${product.productId}">
                        <input type="hidden" name="returnTo" value="/product?id=${product.productId}">
                        <label for="quantity">Quantity</label>
                        <input id="quantity" type="number" name="quantity" value="1" min="1" max="${product.stock}" required>
                        <button class="button" type="submit">Add to cart</button>
                    </form>
                </c:if>
                <form action="${ctx}/wishlist" method="post">
                    <c:set var="saved" value="${wishlistIds[product.productId]}"/>
                    <input type="hidden" name="action" value="${saved ? 'remove' : 'add'}">
                    <input type="hidden" name="productId" value="${product.productId}">
                    <input type="hidden" name="returnTo" value="/product?id=${product.productId}">
                    <button class="button button-outline" type="submit">${saved ? 'Remove from wishlist' : 'Save to wishlist'}</button>
                </form>
            </div>
            <%-- <details> opens and closes without JavaScript --%>
            <div class="accordion">
                <details open>
                    <summary><h2>Key ingredients</h2></summary>
                    <dl class="ingredient-list">
                        <c:forEach items="${product.keyIngredientList}" var="ingredient">
                            <dt><c:out value="${ingredient.name}"/></dt>
                            <dd><c:out value="${ingredient.purpose}"/></dd>
                        </c:forEach>
                    </dl>
                    <p class="hint">These are commonly stated cosmetic uses, not medical claims.</p>
                </details>
                <details>
                    <summary><h2>Full ingredient list</h2></summary>
                    <p><c:out value="${product.ingredients}"/></p>
                    <p class="hint">If you have allergies, read the full list before you buy.</p>
                </details>
                <details>
                    <summary><h2>Delivery and payment</h2></summary>
                    <p>Delivery is free. Pay in cash when your order arrives. You can cancel an order until it is shipped.</p>
                </details>
            </div>
        </div>
    </div>

    <c:if test="${not empty related}">
        <section class="section">
            <div class="section-head">
                <h2>More in <c:out value="${product.categoryName}"/></h2>
                <a href="${ctx}/products?category=${product.categoryId}">View all</a>
            </div>
            <div class="product-grid">
                <c:forEach items="${related}" var="product"><%@ include file="common/product-card.jspf" %></c:forEach>
            </div>
        </section>
    </c:if>
</div>
<jsp:include page="common/footer.jsp"/>
