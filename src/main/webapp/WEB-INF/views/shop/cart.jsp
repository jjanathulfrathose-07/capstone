<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="../common/header.jsp" %>

<main class="container narrow">
    <h1>Your cart</h1>

    <c:choose>
        <c:when test="${empty cart.items}">
            <div class="empty-state">
                <p>Your cart is empty.</p>
                <a href="${ctx}/home" class="button primary">Start shopping</a>
            </div>
        </c:when>
        <c:otherwise>
            <table class="cart-table">
                <thead>
                <tr>
                    <th>Item</th>
                    <th>Price</th>
                    <th>Qty</th>
                    <th>Subtotal</th>
                    <th></th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="line" items="${cart.items}">
                    <tr>
                        <td>
                            <a href="${ctx}/product?id=${line.productId}">${line.productName}</a>
                        </td>
                        <td><fmt:formatNumber value="${line.price}" type="currency" currencySymbol="$"/></td>
                        <td>
                            <form action="${ctx}/cart" method="post" class="inline-form">
                                <input type="hidden" name="_csrf" value="${csrfToken}">
                                <input type="hidden" name="action" value="update">
                                <input type="hidden" name="itemId" value="${line.cartId}">
                                <input type="number" name="quantity" value="${line.quantity}" min="1"
                                       max="${line.stockQty}" class="qty-input">
                                <button type="submit" class="button small">Update</button>
                            </form>
                        </td>
                        <td><fmt:formatNumber value="${line.subtotal}" type="currency" currencySymbol="$"/></td>
                        <td>
                            <form action="${ctx}/cart" method="post" class="inline-form">
                                <input type="hidden" name="_csrf" value="${csrfToken}">
                                <input type="hidden" name="action" value="remove">
                                <input type="hidden" name="itemId" value="${line.cartId}">
                                <button type="submit" class="button small danger">Remove</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>

            <div class="cart-total">
                <h2>Total</h2>
                <p class="price big"><fmt:formatNumber value="${cart.total}" type="currency" currencySymbol="$"/></p>
                <a href="${ctx}/checkout" class="button primary">Proceed to checkout</a>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="../common/footer.jsp" %>