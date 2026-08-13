<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="../common/header.jsp" %>

<main class="container narrow">
    <h1>Checkout</h1>

    <c:choose>
        <c:when test="${empty cart.items}">
            <div class="empty-state">
                <p>Your cart is empty. Add some products first.</p>
                <a href="${ctx}/home" class="button primary">Back to shop</a>
            </div>
        </c:when>
        <c:otherwise>
            <section class="checkout-summary">
                <h2>Order summary</h2>
                <c:forEach var="line" items="${cart.items}">
                    <div class="summary-line">
                        <span>${line.productName} &times; ${line.quantity}</span>
                        <span><fmt:formatNumber value="${line.subtotal}" type="currency" currencySymbol="$"/></span>
                    </div>
                </c:forEach>
                <div class="summary-line total">
                    <span>Total</span>
                    <span class="price big"><fmt:formatNumber value="${cart.total}" type="currency"
                                                             currencySymbol="$"/></span>
                </div>
            </section>

            <form action="${ctx}/checkout" method="post" class="pay-form">
                <input type="hidden" name="_csrf" value="${csrfToken}">
                <p class="muted">This is a demo: no real payment is taken.</p>
                <button type="submit" class="button primary big-btn">Confirm mock payment &amp; place order</button>
            </form>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="../common/footer.jsp" %>