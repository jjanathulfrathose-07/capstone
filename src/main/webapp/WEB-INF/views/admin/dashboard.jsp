<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="../common/header.jsp" %>

<main class="container">
    <h1>Admin dashboard</h1>

    <div class="stat-grid">
        <div class="stat"><span class="stat-value">${stats.totalUsers}</span><span class="stat-label">Users</span></div>
        <div class="stat"><span class="stat-value">${stats.buyers}</span><span class="stat-label">Buyers</span></div>
        <div class="stat"><span class="stat-value">${stats.sellers}</span><span class="stat-label">Sellers</span></div>
        <div class="stat"><span class="stat-value">${stats.totalProducts}</span><span class="stat-label">Products</span></div>
        <div class="stat"><span class="stat-value">${stats.totalOrders}</span><span class="stat-label">Orders</span></div>
        <div class="stat highlight">
            <span class="stat-value"><fmt:formatNumber value="${stats.totalRevenue}" type="currency"
                                                      currencySymbol="$"/></span>
            <span class="stat-label">GMV</span>
        </div>
    </div>

    <h2>Recent orders</h2>
    <c:choose>
        <c:when test="${empty recentOrders}">
            <p class="muted">No orders yet.</p>
        </c:when>
        <c:otherwise>
            <table class="cart-table">
                <thead>
                <tr><th>Order</th><th>Buyer</th><th>Status</th><th>Total</th></tr>
                </thead>
                <tbody>
                <c:forEach var="o" items="${recentOrders}">
                    <tr>
                        <td>#${o.id}</td>
                        <td>${o.buyerName}</td>
                        <td><span class="badge status-${o.status}">${o.status}</span></td>
                        <td><fmt:formatNumber value="${o.totalAmount}" type="currency" currencySymbol="$"/></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>

    <div class="actions">
        <a href="${ctx}/admin/users" class="button">Users</a>
        <a href="${ctx}/admin/products" class="button">Products</a>
        <a href="${ctx}/admin/orders" class="button">Orders</a>
        <a href="${ctx}/admin/reviews" class="button">Reviews</a>
    </div>
</main>

<%@ include file="../common/footer.jsp" %>