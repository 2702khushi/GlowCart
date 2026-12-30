<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="common/header.jsp"><jsp:param name="title" value="Checkout"/><jsp:param name="active" value="checkout"/></jsp:include>
<div class="container section-small">
    <h1>Checkout</h1>
    <form class="cart-layout" action="${ctx}/checkout" method="post">
        <div class="panel">
            <h2>Delivery details</h2>
            <c:if test="${not empty errors}"><p class="form-error" role="alert">Check the marked fields, then place your order.</p></c:if>
            <c:set var="nameValue" value="${pageContext.request.method == 'POST' ? param.customerName : sessionScope.user.fullName}"/>
            <c:set var="phoneValue" value="${pageContext.request.method == 'POST' ? param.phone : sessionScope.user.phone}"/>
            <div class="field-row">
            <div class="field">
                <label for="customerName">Customer name</label>
                <input id="customerName" type="text" name="customerName" autocomplete="name" maxlength="100" required value="<c:out value='${nameValue}'/>" class="${not empty errors.customerName ? 'invalid' : ''}">
                <c:if test="${not empty errors.customerName}"><p class="field-error"><c:out value="${errors.customerName}"/></p></c:if>
            </div>
            <div class="field">
                <label for="phone">Phone number (10 digits)</label>
                <input id="phone" type="tel" name="phone" autocomplete="tel-national" inputmode="numeric" maxlength="10" required value="<c:out value='${phoneValue}'/>" class="${not empty errors.phone ? 'invalid' : ''}">
                <c:if test="${not empty errors.phone}"><p class="field-error"><c:out value="${errors.phone}"/></p></c:if>
            </div>
            </div>
            <div class="field">
                <label for="address">Delivery address (house number, street, area)</label>
                <textarea id="address" name="address" rows="3" maxlength="300" required autocomplete="street-address" class="${not empty errors.address ? 'invalid' : ''}"><c:out value="${param.address}"/></textarea>
                <c:if test="${not empty errors.address}"><p class="field-error"><c:out value="${errors.address}"/></p></c:if>
            </div>
            <div class="field-row three">
            <div class="field">
                <label for="city">City</label>
                <input id="city" type="text" name="city" autocomplete="address-level2" maxlength="60" required value="<c:out value='${param.city}'/>" class="${not empty errors.city ? 'invalid' : ''}">
                <c:if test="${not empty errors.city}"><p class="field-error"><c:out value="${errors.city}"/></p></c:if>
            </div>
            <div class="field">
                <label for="state">State</label>
                <input id="state" type="text" name="state" autocomplete="address-level1" maxlength="50" required value="<c:out value='${param.state}'/>" class="${not empty errors.state ? 'invalid' : ''}">
                <c:if test="${not empty errors.state}"><p class="field-error"><c:out value="${errors.state}"/></p></c:if>
            </div>
            <div class="field">
                <label for="pincode">PIN code</label>
                <input id="pincode" type="text" name="pincode" autocomplete="postal-code" inputmode="numeric" maxlength="6" required value="<c:out value='${param.pincode}'/>" class="${not empty errors.pincode ? 'invalid' : ''}">
                <c:if test="${not empty errors.pincode}"><p class="field-error"><c:out value="${errors.pincode}"/></p></c:if>
            </div>
            </div>
            <h2>Payment</h2>
            <label class="choice"><input type="radio" name="paymentMethod" value="Cash on Delivery" checked>
                <span><strong>Cash on Delivery</strong><br>Pay the delivery person when your order arrives.</span></label>
        </div>
        <aside class="summary">
            <h2>Order summary</h2>
            <ul class="mini-list">
                <c:forEach items="${items}" var="item">
                    <li><img src="${ctx}${item.product.imageUrl}" alt="" width="56" height="56">
                        <span><c:out value="${item.product.productName}"/><br><small class="muted">Quantity ${item.quantity}</small></span>
                        <span>&#8377;<fmt:formatNumber value="${item.subtotal}" pattern="#,##0.##"/></span></li>
                </c:forEach>
            </ul>
            <dl>
                <dt>Subtotal</dt><dd>&#8377;<fmt:formatNumber value="${total}" pattern="#,##0.00"/></dd>
                <dt>Delivery</dt><dd>Free</dd>
                <dt class="total">Total</dt><dd class="total">&#8377;<fmt:formatNumber value="${total}" pattern="#,##0.00"/></dd>
            </dl>
            <%-- The server compares this with the real total. It never trusts it as the price. --%>
            <input type="hidden" name="shownTotal" value="${total}">
            <button class="button button-wide" type="submit">Place order</button>
            <a class="summary-link" href="${ctx}/cart">Back to cart</a>
        </aside>
    </form>
</div>
<jsp:include page="common/footer.jsp"/>
