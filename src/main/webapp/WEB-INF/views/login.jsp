<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="common/header.jsp"><jsp:param name="title" value="Log in"/><jsp:param name="active" value="login"/></jsp:include>

<div class="auth">
    <div class="auth-form">
        <h1>Log in</h1>
        <p>Use your GlowCart account to shop and follow your orders.</p>
        <c:if test="${not empty loginError}"><p class="form-error" role="alert"><c:out value="${loginError}"/></p></c:if>
        <form action="${ctx}/login" method="post">
            <div class="field">
                <label for="email">Email</label>
                <input id="email" type="email" name="email" autocomplete="email" required value="<c:out value='${param.email}'/>">
            </div>
            <div class="field">
                <label for="password">Password</label>
                <input id="password" type="password" name="password" autocomplete="current-password" required>
            </div>
            <button class="button button-wide" type="submit">Log in</button>
        </form>
        <p>New to GlowCart? <a href="${ctx}/register">Create an account</a></p>
    </div>
    <img class="auth-image" src="${ctx}/images/brand.jpg" alt="" width="880" height="1056">
</div>
<jsp:include page="common/footer.jsp"/>
