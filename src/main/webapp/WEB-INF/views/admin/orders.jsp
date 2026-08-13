<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="../common/header.jsp" %>

<main class="container">
    <h1>All orders</h1>
    <table class="cart-table">
        <thead>
        <tr><th>Order</th><th>Buyer</th><th>Status</th><th>Total</th><th>Placed</th></tr>
        </thead>
        <tbody>
        <c:forEach var="o" items="${orders}">
            <tr>
                <td>#${o.id}</td>
                <td>${o.buyerName}</td>
                <td><span class="badge status-${o.status}">${o.status}</span></td>
                <td><fmt:formatNumber value="${o.totalAmount}" type="currency" currencySymbol="$"/></td>
                <td>${o.createdAt}</td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</main>

<%@ include file="../common/footer.jsp" %>