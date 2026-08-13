<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="../common/header.jsp" %>

<main class="container narrow">
    <h1>Sales report</h1>

    <div class="stat-grid">
        <div class="stat">
            <span class="stat-value">${totalProducts}</span>
            <span class="stat-label">Active products</span>
        </div>
        <div class="stat">
            <span class="stat-value">${unitsSold}</span>
            <span class="stat-label">Units sold</span>
        </div>
        <div class="stat highlight">
            <span class="stat-value"><fmt:formatNumber value="${revenue}" type="currency" currencySymbol="$"/></span>
            <span class="stat-label">Revenue</span>
        </div>
    </div>

    <h2>Top products</h2>
    <c:choose>
        <c:when test="${empty topProducts}">
            <p class="muted">No sales yet.</p>
        </c:when>
        <c:otherwise>
            <table class="cart-table">
                <thead>
                <tr><th>#</th><th>Product</th><th>Units</th><th>Revenue</th></tr>
                </thead>
                <tbody>
                <c:forEach var="row" items="${topProducts}" varStatus="idx">
                    <tr>
                        <td>${idx.index + 1}</td>
                        <td>${row.productName}</td>
                        <td>${row.quantitySold}</td>
                        <td><fmt:formatNumber value="${row.revenue}" type="currency" currencySymbol="$"/></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="../common/footer.jsp" %>