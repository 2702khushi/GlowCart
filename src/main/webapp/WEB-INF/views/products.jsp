<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="common/header.jsp"><jsp:param name="title" value="Shop"/><jsp:param name="active" value="shop"/></jsp:include>

<%-- Heading: the chosen category, or "All products" --%>
<c:set var="heading" value="All products"/>
<c:set var="intro" value="Browse the full GlowCart range."/>
<c:set var="headImage" value="/images/hero.jpg"/>
<c:forEach items="${categories}" var="category">
    <c:if test="${category.categoryId == categoryId}">
        <c:set var="heading" value="${category.categoryName}"/>
        <c:set var="intro" value="${category.description}"/>
        <c:set var="headImage" value="${category.imageUrl}"/>
    </c:if>
</c:forEach>

<div class="page-head">
    <div>
        <h1><c:out value="${heading}"/></h1>
        <p><c:out value="${intro}"/></p>
    </div>
    <img src="${ctx}${headImage}" alt="">
</div>

<div class="container section-small">
    <form class="filters" action="${ctx}/products" method="get">
        <div class="field">
            <label for="filter-name">Product name</label>
            <input id="filter-name" type="search" name="q" maxlength="100" value="<c:out value='${q}'/>">
        </div>
        <div class="field">
            <label for="filter-category">Category</label>
            <select id="filter-category" name="category">
                <option value="0">All categories</option>
                <c:forEach items="${categories}" var="category">
                    <option value="${category.categoryId}" ${category.categoryId == categoryId ? 'selected' : ''}><c:out value="${category.categoryName}"/></option>
                </c:forEach>
            </select>
        </div>
        <div class="field">
            <label for="filter-skin">Skin type</label>
            <select id="filter-skin" name="skin">
                <option value="">All skin types</option>
                <c:forEach items="${skinTypes}" var="type">
                    <option ${type == skin ? 'selected' : ''}>${type}</option>
                </c:forEach>
            </select>
        </div>
        <div class="field">
            <label for="filter-sort">Sort by</label>
            <select id="filter-sort" name="sort">
                <option value="newest">Newest first</option>
                <option value="bestsellers" ${sort == 'bestsellers' ? 'selected' : ''}>Best sellers</option>
                <option value="rating" ${sort == 'rating' ? 'selected' : ''}>Demo rating</option>
                <option value="price-low" ${sort == 'price-low' ? 'selected' : ''}>Price: low to high</option>
                <option value="price-high" ${sort == 'price-high' ? 'selected' : ''}>Price: high to low</option>
            </select>
        </div>
        <button class="button" type="submit">Apply filters</button>
    </form>

    <div class="result-line">
        <p><strong>${totalProducts}</strong> ${totalProducts == 1 ? 'product' : 'products'}
            <c:if test="${not empty skin}"> listed for ${fn:toLowerCase(skin)} skin</c:if>
            <c:if test="${not empty q}"> matching &ldquo;<c:out value="${q}"/>&rdquo;</c:if></p>
        <c:if test="${not empty q or categoryId > 0 or not empty skin}"><a href="${ctx}/products">Clear filters</a></c:if>
    </div>
    <c:if test="${not empty skin}">
        <p class="hint">This filter uses the skin types recorded for each product. It is shopping information, not a medical recommendation.</p>
    </c:if>

    <c:choose>
        <c:when test="${empty products}">
            <div class="empty-state">
                <h2>No products match these filters</h2>
                <p>Try a shorter name, or choose a different category or skin type.</p>
                <a class="button" href="${ctx}/products">Show all products</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="product-grid">
                <c:forEach items="${products}" var="product"><%@ include file="common/product-card.jspf" %></c:forEach>
            </div>
        </c:otherwise>
    </c:choose>

    <c:if test="${totalPages > 1}">
        <nav class="page-numbers" aria-label="Pages">
            <c:forEach begin="1" end="${totalPages}" var="number">
                <%-- c:url and c:param build a safe link that keeps the chosen filters --%>
                <c:url value="/products" var="pageLink">
                    <c:param name="q" value="${q}"/>
                    <c:param name="category" value="${categoryId}"/>
                    <c:param name="skin" value="${skin}"/>
                    <c:param name="sort" value="${sort}"/>
                    <c:param name="page" value="${number}"/>
                </c:url>
                <a href="<c:out value='${pageLink}'/>" ${number == currentPage ? 'class="active" aria-current="page"' : ''}>${number}</a>
            </c:forEach>
        </nav>
    </c:if>
</div>
<jsp:include page="common/footer.jsp"/>
