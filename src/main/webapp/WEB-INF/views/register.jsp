<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="common/header.jsp"><jsp:param name="title" value="Create an account"/><jsp:param name="active" value="register"/></jsp:include>
<div class="auth">
    <div class="auth-form">
        <h1>Create an account</h1>
        <p>Save your cart, keep a wishlist and see every order in one place.</p>
        <form action="${ctx}/register" method="post">
            <div class="field">
                <label for="fullName">Full name</label>
                <input id="fullName" type="text" name="fullName" autocomplete="name" maxlength="100" required value="<c:out value='${param.fullName}'/>" class="${not empty errors.fullName ? 'invalid' : ''}">
                <c:if test="${not empty errors.fullName}"><p class="field-error"><c:out value="${errors.fullName}"/></p></c:if>
            </div>
            <div class="field">
                <label for="email">Email</label>
                <input id="email" type="email" name="email" autocomplete="email" maxlength="100" required value="<c:out value='${param.email}'/>" class="${not empty errors.email ? 'invalid' : ''}">
                <c:if test="${not empty errors.email}"><p class="field-error"><c:out value="${errors.email}"/></p></c:if>
            </div>
            <div class="field">
                <label for="phone">Phone number (10 digits)</label>
                <input id="phone" type="tel" name="phone" autocomplete="tel-national" inputmode="numeric" maxlength="10" required value="<c:out value='${param.phone}'/>" class="${not empty errors.phone ? 'invalid' : ''}">
                <c:if test="${not empty errors.phone}"><p class="field-error"><c:out value="${errors.phone}"/></p></c:if>
            </div>
            <div class="field">
                <label for="password">Password (8 or more characters, with a letter and a number)</label>
                <input id="password" type="password" name="password" autocomplete="new-password" maxlength="64" required class="${not empty errors.password ? 'invalid' : ''}">
                <c:if test="${not empty errors.password}"><p class="field-error"><c:out value="${errors.password}"/></p></c:if>
            </div>
            <div class="field">
                <label for="confirmPassword">Confirm password</label>
                <input id="confirmPassword" type="password" name="confirmPassword" autocomplete="new-password" maxlength="64" required class="${not empty errors.confirmPassword ? 'invalid' : ''}">
                <c:if test="${not empty errors.confirmPassword}"><p class="field-error"><c:out value="${errors.confirmPassword}"/></p></c:if>
            </div>
            <button class="button button-wide" type="submit">Create account</button>
        </form>
        <p>Already have an account? <a href="${ctx}/login">Log in</a></p>
    </div>
    <img class="auth-image" src="${ctx}/images/categories/skincare.jpg" alt="" width="880" height="1100">
</div>
<jsp:include page="common/footer.jsp"/>
