<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="../common/header.jsp" %>

<main class="container">
    <h1>Seller dashboard</h1>
    <p class="muted">Welcome back, ${sessionUser.name}</p>

    <div class="stat-grid">
        <div class="stat">
            <span class="stat-value">${stats.totalProducts}</span>
            <span class="stat-label">Products</span>
        </div>
        <div class="stat">
            <span class="stat-value">${stats.activeProducts}</span>
            <span class="stat-label">Active</span>
        </div>
        <div class="stat">
            <span class="stat-value">${stats.totalOrders}</span>
            <span class="stat-label">Orders</span>
        </div>
        <div class="stat">
            <span class="stat-value accent">${stats.pendingOrders}</span>
            <span class="stat-label">Pending</span>
        </div>
        <div class="stat">
            <span class="stat-value">${stats.shippedOrders}</span>
            <span class="stat-label">Shipped</span>
        </div>
        <div class="stat">
            <span class="stat-value">${stats.deliveredOrders}</span>
            <span class="stat-label">Delivered</span>
        </div>
        <div class="stat highlight">
            <span class="stat-value"><fmt:formatNumber value="${stats.revenue}" type="currency" currencySymbol="$"/></span>
            <span class="stat-label">Revenue</span>
        </div>
    </div>

    <h2>Low stock alert</h2>
    <c:choose>
        <c:when test="${empty stats.lowStockProducts}">
            <p class="muted">No low-stock products. All good!</p>
        </c:when>
        <c:otherwise>
            <table class="cart-table">
                <thead>
                <tr><th>Product</th><th>Category</th><th>Stock</th><th>Action</th></tr>
                </thead>
                <tbody>
                <c:forEach var="p" items="${stats.lowStockProducts}">
                    <tr>
                        <td>${p.name}</td>
                        <td>${p.category}</td>
                        <td class="danger-text">${p.stockQty}</td>
                        <td><a href="${ctx}/seller/product-edit?id=${p.id}" class="button small">Restock</a></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>

    <div class="actions">
        <a href="${ctx}/seller/product-new" class="button primary">Add product</a>
        <a href="${ctx}/seller/orders" class="button">Manage orders</a>
        <a href="${ctx}/seller/sales" class="button">Sales report</a>
    </div>
</main>

<%@ include file="../common/footer.jsp" %>