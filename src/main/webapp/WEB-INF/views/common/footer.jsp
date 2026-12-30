<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- Bottom of every customer page --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
</main>
<footer class="site-footer">
    <div class="container footer-grid">
        <div>
            <a class="logo" href="${ctx}/home">GlowCart</a>
            <p>Skincare, makeup, haircare and personal care, with every ingredient listed.</p>
            <a class="button button-light" href="${ctx}/products">Explore products</a>
        </div>
        <nav aria-label="Shop">
            <h2>Shop</h2>
            <a href="${ctx}/products?sort=bestsellers">Best sellers</a>
            <a href="${ctx}/products?sort=newest">New arrivals</a>
            <c:forEach items="${categories}" var="menuCategory">
                <a href="${ctx}/products?category=${menuCategory.categoryId}"><c:out value="${menuCategory.categoryName}"/></a>
            </c:forEach>
        </nav>
        <nav aria-label="Skin type">
            <h2>Skin type</h2>
            <a href="${ctx}/products?skin=Normal">Normal</a>
            <a href="${ctx}/products?skin=Oily">Oily</a>
            <a href="${ctx}/products?skin=Dry">Dry</a>
            <a href="${ctx}/products?skin=Combination">Combination</a>
        </nav>
        <nav aria-label="Your account">
            <h2>Your account</h2>
            <a href="${ctx}/orders">My orders</a>
            <a href="${ctx}/cart">Cart</a>
            <a href="${ctx}/wishlist">Wishlist</a>
            <a href="${ctx}/admin/login">Store admin</a>
        </nav>
    </div>
    <p class="container footer-note">GlowCart is an MCA academic project. Product ratings are demo values.
        Skin-type and ingredient details are general shopping information, not medical advice.</p>
</footer>
</body>
</html>
