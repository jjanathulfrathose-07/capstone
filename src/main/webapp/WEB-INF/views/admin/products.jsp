<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="../common/header.jsp" %>

<main class="container">
    <div class="page-title">
        <h1>All products</h1>
    </div>
    <table class="cart-table">
        <thead>
        <tr><th>ID</th><th>Product</th><th>Seller</th><th>Category</th><th>Price</th><th>Stock</th><th></th></tr>
        </thead>
        <tbody>
        <c:forEach var="p" items="${products}">
            <tr>
                <td>${p.id}</td>
                <td><a href="${ctx}/product?id=${p.id}">${p.name}</a></td>
                <td>${p.sellerName}</td>
                <td>${p.category}</td>
                <td><fmt:formatNumber value="${p.price}" type="currency" currencySymbol="$"/></td>
                <td>${p.stockQty}</td>
                <td>
                    <form action="${ctx}/admin/product-delete" method="post" class="inline-form"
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
</main>

<%@ include file="../common/footer.jsp" %>