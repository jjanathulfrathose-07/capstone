<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="../common/header.jsp" %>

<main class="container">
    <h1>Order management</h1>

    <c:choose>
        <c:when test="${empty orders}">
            <div class="empty-state"><p>No orders contain your products yet.</p></div>
        </c:when>
        <c:otherwise>
            <c:forEach var="order" items="${orders}">
                <div class="card order-card">
                    <div class="order-head">
                        <h3>Order #${order.id}</h3>
                        <span class="badge status-${order.status}">${order.status}</span>
                        <span class="muted">${order.createdAt} &middot; ${order.buyerName}</span>
                    </div>
                    <table class="cart-table">
                        <thead>
                        <tr><th>Item</th><th>Qty</th><th>Subtotal</th></tr>
                        </thead>
                        <tbody>
                        <c:forEach var="item" items="${order.items}">
                            <tr>
                                <td>${item.productName}</td>
                                <td>${item.quantity}</td>
                                <td><fmt:formatNumber value="${item.lineTotal}" type="currency" currencySymbol="$"/></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                    <p class="price">
                        Total: <fmt:formatNumber value="${order.totalAmount}" type="currency" currencySymbol="$"/>
                    </p>
                    <form action="${ctx}/seller/order-status" method="post" class="inline-form">
                        <input type="hidden" name="_csrf" value="${csrfToken}">
                        <input type="hidden" name="id" value="${order.id}">
                        <input type="hidden" name="returnTo" value="orders">
                        <select name="status">
                            <c:forEach var="st" items="${allowedTransitions}">
                                <option value="${st}" ${order.status == st ? 'selected' : ''}>${st}</option>
                            </c:forEach>
                        </select>
                        <button type="submit" class="button small">Update status</button>
                    </form>
                </div>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="../common/footer.jsp" %>