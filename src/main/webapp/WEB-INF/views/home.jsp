<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="common/header.jsp"><jsp:param name="title" value="Skincare, makeup and haircare"/><jsp:param name="active" value="home"/></jsp:include>

<section class="hero">
    <picture>
        <source media="(max-width: 760px)" srcset="${ctx}/images/hero-mobile.jpg">
        <img class="hero-image" src="${ctx}/images/hero.jpg" width="2200" height="1240" fetchpriority="high"
             alt="GlowCart cleanser, serums and night cream standing on pale stone in soft window light">
    </picture>
    <div class="container">
        <div class="hero-text">
            <h1>Beauty, clearly labelled</h1>
            <p>Skincare and makeup that lists every ingredient, says what the key ones are for, and tells you which skin types it suits.</p>
            <div class="button-row">
                <a class="button" href="${ctx}/products?sort=bestsellers">Shop now</a>
                <a class="button button-outline" href="${ctx}/products">Explore products</a>
            </div>
        </div>
    </div>
</section>

<c:if test="${not empty featured}">
    <section class="container section reveal" id="featured">
        <div class="section-head">
            <h2>Featured products</h2>
            <a href="${ctx}/products">View all products</a>
        </div>
        <div class="product-grid">
            <c:forEach items="${featured}" var="product"><%@ include file="common/product-card.jspf" %></c:forEach>
        </div>
    </section>
</c:if>

<section class="container section reveal">
    <div class="section-head"><h2>Shop by category</h2></div>
    <div class="category-grid">
        <c:forEach items="${categories}" var="category">
            <a class="category-card" href="${ctx}/products?category=${category.categoryId}">
                <span class="frame"><img src="${ctx}${category.imageUrl}" alt="" loading="lazy" width="880" height="1100"></span>
                <strong><c:out value="${category.categoryName}"/></strong>
                <span><c:out value="${category.description}"/></span>
            </a>
        </c:forEach>
    </div>
</section>

<section class="brand-message">
    <img src="${ctx}/images/brand.jpg" alt="An open jar of white face cream" loading="lazy" width="880" height="1056">
    <div class="reveal">
        <h2>Skincare should be able to explain itself</h2>
        <p>A long ingredient list means little if nobody tells you what it says. So we name each key ingredient and what it is commonly used for, right beside the product.</p>
        <p>Then you decide what belongs on your skin.</p>
        <a class="button button-outline" href="#skin-types">Find your skin type</a>
    </div>
</section>

<c:if test="${not empty bestSellers}">
    <section class="container section reveal">
        <div class="section-head">
            <h2>Best sellers</h2>
            <a href="${ctx}/products?sort=bestsellers">View all best sellers</a>
        </div>
        <div class="product-grid">
            <c:forEach items="${bestSellers}" var="product"><%@ include file="common/product-card.jspf" %></c:forEach>
        </div>
    </section>
</c:if>

<section class="band" id="skin-types">
    <div class="container reveal">
        <div class="section-head">
            <h2>Shop by skin type</h2>
            <p>Choose one to see the products listed as suitable for it.</p>
        </div>
        <div class="skin-grid">
            <a href="${ctx}/products?skin=Normal">
                <img src="${ctx}/images/skin/normal.jpg" alt="" loading="lazy" width="640" height="800">
                <strong>Normal</strong><span>Neither very oily nor very dry</span></a>
            <a href="${ctx}/products?skin=Oily">
                <img src="${ctx}/images/skin/oily.jpg" alt="" loading="lazy" width="640" height="800">
                <strong>Oily</strong><span>Looks shiny through the day</span></a>
            <a href="${ctx}/products?skin=Dry">
                <img src="${ctx}/images/skin/dry.jpg" alt="" loading="lazy" width="640" height="800">
                <strong>Dry</strong><span>Often feels tight or rough</span></a>
            <a href="${ctx}/products?skin=Combination">
                <img src="${ctx}/images/skin/combination.jpg" alt="" loading="lazy" width="640" height="800">
                <strong>Combination</strong><span>Oily in some areas, dry in others</span></a>
        </div>
    </div>
</section>

<c:if test="${not empty newArrivals}">
    <section class="container section reveal">
        <div class="section-head">
            <h2>New arrivals</h2>
            <a href="${ctx}/products?sort=newest">View all new arrivals</a>
        </div>
        <div class="product-grid">
            <c:forEach items="${newArrivals}" var="product"><%@ include file="common/product-card.jspf" %></c:forEach>
        </div>
    </section>
</c:if>

<c:if test="${not empty spotlight}">
    <section class="container section">
        <div class="spotlight">
            <img src="${ctx}${spotlight.imageUrl}" alt="<c:out value='${spotlight.productName}'/>" loading="lazy" width="880" height="1100">
            <div class="reveal">
                <h2>What is in the <c:out value="${spotlight.productName}"/>?</h2>
                <dl class="ingredient-list">
                    <c:forEach items="${spotlight.keyIngredientList}" var="ingredient">
                        <dt><c:out value="${ingredient.name}"/></dt>
                        <dd><c:out value="${ingredient.purpose}"/></dd>
                    </c:forEach>
                </dl>
                <a class="button button-outline" href="${ctx}/product?id=${spotlight.productId}">See all ingredients</a>
            </div>
        </div>
    </section>
</c:if>
<jsp:include page="common/footer.jsp"/>
