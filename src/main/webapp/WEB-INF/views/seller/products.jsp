<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="../common/header.jsp" %>

<main class="container">
    <div class="page-title">
        <h1>My products</h1>
        <a href="${ctx}/seller/product-new" class="button primary">Add product</a>
    </div>

    <c:choose>
        <c:when test="${empty products}">
            <div class="empty-state"><p>You have not listed any products yet.</p></div>
        </c:when>
        <c:otherwise>
            <table class="cart-table">
                <thead>
                <tr>
                    <th>Product</th>
                    <th>Category</th>
                    <th>Price</th>
                    <th>Stock</th>
                    <th>Rating</th>
                    <th></th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="p" items="${products}">
                    <tr>
                        <td><a href="${ctx}/product?id=${p.id}">${p.name}</a></td>
                        <td>${p.category}</td>
                        <td><fmt:formatNumber value="${p.price}" type="currency" currencySymbol="$"/></td>
                        <td>${p.stockQty}
                            <c:if test="${!p.inStock}"><span class="badge out-of-stock">out</span></c:if>
                        </td>
                        <td>${p.averageRating > 0 ? p.averageRating : '-'} (${p.reviewCount})</td>
                        <td class="row-actions">
                            <a href="${ctx}/seller/product-edit?id=${p.id}" class="button small">Edit</a>
                            <form action="${ctx}/seller/product-delete" method="post" class="inline-form"
                                  onsubmit="return confirm('Delete this product?');">
                                <input type="hidden" name="_csrf" value="${csrfToken}">
                                <input type="hidden" name="id" value="${p.id}">
                                <input type="hidden" name="returnTo" value="products">
                                <button type="submit" class="button small danger">Delete</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="../common/footer.jsp" %>