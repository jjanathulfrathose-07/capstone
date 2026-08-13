<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="../common/header.jsp" %>

<main class="container narrow">
    <a href="${ctx}/home" class="back">&larr; Back to shop</a>

    <c:choose>
        <c:when test="${product == null}">
            <div class="empty-state"><p>This product is no longer available.</p></div>
        </c:when>
        <c:otherwise>
            <section class="detail">
                <div class="detail-thumb">
                    <c:choose>
                        <c:when test="${not empty product.imageUrl}">
                            <img src="${product.imageUrl}" alt="${product.name}">
                        </c:when>
                        <c:otherwise>
                            <div class="placeholder large">${product.name}</div>
                        </c:otherwise>
                    </c:choose>
                </div>
                <div class="detail-body">
                    <span class="category">${product.category}</span>
                    <h1>${product.name}</h1>
                    <p class="seller">Sold by ${product.sellerName}</p>
                    <div class="rating">
                        <fmt:formatNumber value="${product.averageRating}" maxFractionDigits="1"/>
                        / 5
                        (<c:out value="${product.reviewCount}"/> review(s))
                    </div>
                    <p class="price big"><fmt:formatNumber value="${product.price}" type="currency"
                                                          currencySymbol="$"/></p>
                    <p class="description">${product.description}</p>

                    <c:choose>
                        <c:when test="${product.inStock}">
                            <form action="${ctx}/cart" method="post" class="inline-form">
                                <input type="hidden" name="_csrf" value="${csrfToken}">
                                <input type="hidden" name="action" value="add">
                                <input type="hidden" name="productId" value="${product.id}">
                                <label for="qty">Qty</label>
                                <input type="number" id="qty" name="quantity" value="1" min="1"
                                       max="${product.stockQty}">
                                <button type="submit" class="button primary">Add to cart</button>
                            </form>
                        </c:when>
                        <c:otherwise>
                            <p class="out-of-stock large">Out of stock</p>
                        </c:otherwise>
                    </c:choose>
                </div>
            </section>

            <section class="reviews">
                <h2>Reviews</h2>
                <c:if test="${sessionUser != null && canReview && !hasReviewed}">
                    <form action="${ctx}/product" method="post" class="review-form">
                        <input type="hidden" name="_csrf" value="${csrfToken}">
                        <input type="hidden" name="id" value="${product.id}">
                        <label for="rating">Your rating</label>
                        <select id="rating" name="rating">
                            <option value="5">5 - Excellent</option>
                            <option value="4">4 - Good</option>
                            <option value="3">3 - Okay</option>
                            <option value="2">2 - Poor</option>
                            <option value="1">1 - Terrible</option>
                        </select>
                        <label for="comment">Comment (optional)</label>
                        <textarea id="comment" name="comment" rows="4" maxlength="2000"></textarea>
                        <button type="submit" class="button primary">Post review</button>
                    </form>
                </c:if>

                <c:choose>
                    <c:when test="${empty reviews}">
                        <p>No reviews yet.</p>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="r" items="${reviews}">
                            <article class="review">
                                <div class="review-head">
                                    <strong>${r.userName}</strong>
                                    <span class="stars">${r.rating}/5</span>
                                    <span class="date">${r.createdAt}</span>
                                </div>
                                <p>${r.comment}</p>
                            </article>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </section>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="../common/footer.jsp" %>