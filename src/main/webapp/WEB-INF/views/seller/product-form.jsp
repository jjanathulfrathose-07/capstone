<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="../common/header.jsp" %>

<main class="container narrow">
    <c:choose>
        <c:when test="${empty product.id}">
            <h1>Add a product</h1>
            <form action="${ctx}/seller/product-create" method="post" class="auth-form">
        </c:when>
        <c:otherwise>
            <h1>Edit product</h1>
            <form action="${ctx}/seller/product-update" method="post" class="auth-form">
                <input type="hidden" name="id" value="${product.id}">
                <input type="hidden" name="returnTo" value="products">
        </c:otherwise>
    </c:choose>
    <input type="hidden" name="_csrf" value="${csrfToken}">
    <label for="name">Name</label>
    <input type="text" id="name" name="name" required value="${product.name}">
    <label for="description">Description</label>
    <textarea id="description" name="description" rows="5" required maxlength="2000">${product.description}</textarea>
    <div class="form-row">
        <div>
            <label for="price">Price ($)</label>
            <input type="number" id="price" name="price" required min="0.01" step="0.01" value="${product.price}">
        </div>
        <div>
            <label for="stockQty">Stock quantity</label>
            <input type="number" id="stockQty" name="stockQty" required min="0" step="1" value="${product.stockQty}">
        </div>
    </div>
    <label for="category">Category</label>
    <select id="category" name="category">
        <c:forEach var="cat" items="${categories}">
            <option value="${cat}" ${product.category == cat ? 'selected' : ''}>${cat}</option>
        </c:forEach>
    </select>
    <label for="imageUrl">Image URL (optional)</label>
    <input type="url" id="imageUrl" name="imageUrl" value="${product.imageUrl}"
           placeholder="https://example.com/image.jpg">
    <button type="submit" class="button primary">Save product</button>
    </form>
</main>

<%@ include file="../common/footer.jsp" %>