<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="../common/header.jsp" %>

<main class="container narrow">
    <section class="success-hero">
        <h1>Order placed!</h1>
        <p>Thank you, ${sessionUser.name}. Your order #${order.id} is being processed.</p>
    </section>

    <section class="checkout-summary">
        <h2>Order #${order.id} &mdash; ${order.status}</h2>
        <c:forEach var="item" items="${order.items}">
            <div class="summary-line">
                <span>${item.productName} &times; ${item.quantity}</span>
                <span><fmt:formatNumber value="${item.lineTotal}" type="currency" currencySymbol="$"/></span>
            </div>
        </c:forEach>
        <div class="summary-line total">
            <span>Total</span>
            <span class="price big"><fmt:formatNumber value="${order.totalAmount}" type="currency"
                                                     currencySymbol="$"/></span>
        </div>
    </section>

    <div class="actions">
        <a href="${ctx}/orders" class="button">View my orders</a>
        <a href="${ctx}/home" class="button primary">Keep shopping</a>
    </div>
</main>

<%@ include file="../common/footer.jsp" %>