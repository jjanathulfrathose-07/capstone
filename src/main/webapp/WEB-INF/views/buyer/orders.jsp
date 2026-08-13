<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="../common/header.jsp" %>

<main class="container">
    <h1>My orders</h1>

    <c:choose>
        <c:when test="${empty orders}">
            <div class="empty-state">
                <p>You have not placed any orders yet.</p>
                <a href="${ctx}/home" class="button primary">Start shopping</a>
            </div>
        </c:when>
        <c:otherwise>
            <c:forEach var="order" items="${orders}">
                <div class="card order-card">
                    <div class="order-head">
                        <h3>Order #${order.id}</h3>
                        <span class="badge status-${order.status}">${order.status}</span>
                        <span class="muted">${order.createdAt}</span>
                    </div>
                    <p class="price"><fmt:formatNumber value="${order.totalAmount}" type="currency"
                                                      currencySymbol="$"/></p>
                </div>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="../common/footer.jsp" %>