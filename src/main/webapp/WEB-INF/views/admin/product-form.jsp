<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="header.jsp"><jsp:param name="title" value="${product.productId > 0 ? 'Edit product' : 'Add product'}"/><jsp:param name="active" value="products"/></jsp:include>

<nav class="breadcrumb" aria-label="Breadcrumb"><a href="${ctx}/admin/products">Products</a> / <span>${product.productId > 0 ? 'Edit' : 'Add'}</span></nav>
<h1>${product.productId > 0 ? 'Edit product' : 'Add product'}</h1>
<c:if test="${not empty errors}"><p class="form-error" role="alert">Nothing was saved. Check the marked fields. If you chose an image, choose it again.</p></c:if>

<%-- After an error, show the price exactly as the admin typed it --%>
<c:set var="priceValue" value="${pageContext.request.method == 'POST' ? param.price : product.price}"/>

<form class="product-form" action="${ctx}/admin/product-form${product.productId > 0 ? '?id=' : ''}${product.productId > 0 ? product.productId : ''}"
      method="post" enctype="multipart/form-data">
    <div class="panel">
        <h2>Details</h2>
        <div class="field">
            <label for="productName">Product name</label>
            <input id="productName" type="text" name="productName" maxlength="100" required value="<c:out value='${product.productName}'/>">
            <c:if test="${not empty errors.productName}"><p class="field-error"><c:out value="${errors.productName}"/></p></c:if>
        </div>
        <div class="field">
            <label for="description">Description</label>
            <textarea id="description" name="description" rows="3" maxlength="1000" required><c:out value="${product.description}"/></textarea>
            <c:if test="${not empty errors.description}"><p class="field-error"><c:out value="${errors.description}"/></p></c:if>
        </div>
        <div class="field">
            <label for="ingredients">Full ingredient list, separated by commas</label>
            <textarea id="ingredients" name="ingredients" rows="3" maxlength="2000" required><c:out value="${product.ingredients}"/></textarea>
            <c:if test="${not empty errors.ingredients}"><p class="field-error"><c:out value="${errors.ingredients}"/></p></c:if>
        </div>
        <div class="field">
            <label for="keyIngredients">Key ingredients, one on each line</label>
            <textarea id="keyIngredients" name="keyIngredients" rows="4" maxlength="2000" required placeholder="Glycerin: commonly used to attract water"><c:out value="${product.keyIngredients}"/></textarea>
            <p class="hint">Write the name, a colon, then what it is commonly used for.</p>
            <c:if test="${not empty errors.keyIngredients}"><p class="field-error"><c:out value="${errors.keyIngredients}"/></p></c:if>
        </div>
        <fieldset class="field">
            <legend>Suitable skin types</legend>
            <div class="check-row">
                <c:forEach items="${allSkinTypes}" var="type">
                    <c:set var="checked" value=""/>
                    <c:forEach items="${product.skinTypes}" var="selected"><c:if test="${selected == type}"><c:set var="checked" value="checked"/></c:if></c:forEach>
                    <label><input type="checkbox" name="skinTypes" value="${type}" ${checked}> ${type}</label>
                </c:forEach>
            </div>
            <c:if test="${not empty errors.skinTypes}"><p class="field-error"><c:out value="${errors.skinTypes}"/></p></c:if>
        </fieldset>
    </div>
    <div>
        <div class="panel">
            <h2>Price and stock</h2>
            <div class="field">
                <label for="categoryId">Category</label>
                <select id="categoryId" name="categoryId" required>
                    <option value="">Choose a category</option>
                    <c:forEach items="${categories}" var="category">
                        <option value="${category.categoryId}" ${category.categoryId == product.categoryId ? 'selected' : ''}><c:out value="${category.categoryName}"/></option>
                    </c:forEach>
                </select>
                <c:if test="${not empty errors.categoryId}"><p class="field-error"><c:out value="${errors.categoryId}"/></p></c:if>
            </div>
            <div class="field">
                <label for="price">Price in rupees</label>
                <input id="price" type="number" name="price" min="1" max="100000" step="0.01" required value="<c:out value='${priceValue}'/>">
                <c:if test="${not empty errors.price}"><p class="field-error"><c:out value="${errors.price}"/></p></c:if>
            </div>
            <c:choose>
                <c:when test="${product.productId > 0}">
                    <p class="hint">Stock is ${product.stock}. Change it on the <a href="${ctx}/admin/stock">Stock page</a>.</p>
                </c:when>
                <c:otherwise>
                    <div class="field">
                        <label for="stock">Stock quantity</label>
                        <input id="stock" type="number" name="stock" min="0" max="10000" required value="${product.stock < 0 ? '' : product.stock}">
                        <c:if test="${not empty errors.stock}"><p class="field-error"><c:out value="${errors.stock}"/></p></c:if>
                    </div>
                </c:otherwise>
            </c:choose>
            <div class="field">
                <label for="lowStockLimit">Alert me when stock is at or below</label>
                <input id="lowStockLimit" type="number" name="lowStockLimit" min="0" max="10000" required value="${product.lowStockLimit < 0 ? '' : product.lowStockLimit}">
                <c:if test="${not empty errors.lowStockLimit}"><p class="field-error"><c:out value="${errors.lowStockLimit}"/></p></c:if>
            </div>
            <label class="check-line"><input type="checkbox" name="featured" ${product.featured ? 'checked' : ''}> Show in Featured products on the home page</label>
        </div>
        <div class="panel">
            <h2>Picture</h2>
            <c:if test="${not empty product.image}"><img class="form-image" src="${ctx}${product.imageUrl}" alt="Current picture" width="880" height="1100"></c:if>
            <div class="field">
                <label for="imageFile">${empty product.image ? 'Choose a picture' : 'Replace the picture'}</label>
                <input id="imageFile" type="file" name="imageFile" accept="image/jpeg,image/png,image/webp">
                <p class="hint">JPG, PNG or WebP, up to 2 MB. An upright picture looks best.</p>
                <c:if test="${not empty errors.imageFile}"><p class="field-error"><c:out value="${errors.imageFile}"/></p></c:if>
            </div>
        </div>
        <div class="button-row">
            <button class="button" type="submit">Save product</button>
            <a class="button button-outline" href="${ctx}/admin/products">Cancel</a>
        </div>
    </div>
</form>
<jsp:include page="footer.jsp"/>
