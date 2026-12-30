<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="header.jsp"><jsp:param name="title" value="Categories"/><jsp:param name="active" value="categories"/></jsp:include>

<div class="admin-head"><h1>Categories</h1></div>
<div class="admin-columns">
    <section class="panel">
        <h2>All categories</h2>
        <c:choose>
            <c:when test="${empty categories}"><p>No categories yet. Add the first one with the form.</p></c:when>
            <c:otherwise>
                <ul class="category-list">
                    <c:forEach items="${categories}" var="item">
                        <li>
                            <img src="${ctx}${item.imageUrl}" alt="" width="64" height="80" loading="lazy">
                            <div><strong><c:out value="${item.categoryName}"/></strong>
                                <p class="muted"><c:out value="${item.description}"/></p>
                                <small>${item.productCount} ${item.productCount == 1 ? 'product' : 'products'}</small></div>
                            <div class="actions">
                                <a href="${ctx}/admin/categories?edit=${item.categoryId}" aria-label="Edit <c:out value='${item.categoryName}'/>">Edit</a>
                                <c:if test="${item.productCount == 0}">
                                    <details class="confirm-inline">
                                        <summary>Delete</summary>
                                        <form action="${ctx}/admin/categories" method="post">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="categoryId" value="${item.categoryId}">
                                            <button class="button button-small button-danger" type="submit">Yes, delete</button>
                                        </form>
                                    </details>
                                </c:if>
                            </div>
                        </li>
                    </c:forEach>
                </ul>
                <p class="hint">A category can be deleted only when it has no products, including hidden ones.</p>
            </c:otherwise>
        </c:choose>
    </section>
    <section class="panel">
        <h2>${category.categoryId > 0 ? 'Edit category' : 'Add a category'}</h2>
        <form action="${ctx}/admin/categories" method="post" enctype="multipart/form-data">
            <input type="hidden" name="action" value="save">
            <input type="hidden" name="categoryId" value="${category.categoryId}">
            <div class="field">
                <label for="categoryName">Name</label>
                <input id="categoryName" type="text" name="categoryName" maxlength="50" required value="<c:out value='${category.categoryName}'/>">
                <c:if test="${not empty errors.categoryName}"><p class="field-error"><c:out value="${errors.categoryName}"/></p></c:if>
            </div>
            <div class="field">
                <label for="description">Description</label>
                <textarea id="description" name="description" rows="3" maxlength="255" required><c:out value="${category.description}"/></textarea>
                <c:if test="${not empty errors.description}"><p class="field-error"><c:out value="${errors.description}"/></p></c:if>
            </div>
            <div class="field">
                <label for="imageFile">Picture (optional)</label>
                <input id="imageFile" type="file" name="imageFile" accept="image/jpeg,image/png,image/webp">
                <p class="hint">JPG, PNG or WebP, up to 2 MB. An upright picture looks best.</p>
                <c:if test="${not empty errors.imageFile}"><p class="field-error"><c:out value="${errors.imageFile}"/></p></c:if>
            </div>
            <div class="button-row">
                <button class="button" type="submit">Save category</button>
                <c:if test="${category.categoryId > 0}"><a class="button button-outline" href="${ctx}/admin/categories">Cancel</a></c:if>
            </div>
        </form>
    </section>
</div>
<jsp:include page="footer.jsp"/>
