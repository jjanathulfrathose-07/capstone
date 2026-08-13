<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="../common/header.jsp" %>

<main class="container">
    <div class="page-title">
        <h1>All reviews</h1>
    </div>
    <table class="cart-table">
        <thead>
        <tr><th>ID</th><th>Product</th><th>User</th><th>Rating</th><th>Comment</th><th></th></tr>
        </thead>
        <tbody>
        <c:forEach var="r" items="${reviews}">
            <tr>
                <td>${r.id}</td>
                <td>${r.productId}</td>
                <td>${r.userName}</td>
                <td>${r.rating}/5</td>
                <td>${r.comment}</td>
                <td>
                    <form action="${ctx}/admin/review-delete" method="post" class="inline-form"
                          onsubmit="return confirm('Delete this review?');">
                        <input type="hidden" name="_csrf" value="${csrfToken}">
                        <input type="hidden" name="id" value="${r.id}">
                        <input type="hidden" name="returnTo" value="reviews">
                        <button type="submit" class="button small danger">Delete</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</main>

<%@ include file="../common/footer.jsp" %>