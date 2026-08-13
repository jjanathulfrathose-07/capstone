<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="../common/header.jsp" %>

<main class="container">
    <section class="hero">
        <h1>Everything you need, from sellers you trust.</h1>
        <p>Browse, review and order from local independent sellers.</p>
        <form class="search" action="${ctx}/home" method="get">
            <input type="search" name="q" placeholder="Search products..." value="${keyword}"
                   aria-label="Search products">
            <button type="submit" class="button primary">Search</button>
        </form>
    </section>

    <div class="catalog">
        <aside class="filters">
            <h2>Categories</h2>
            <a class="${empty selectedCategory ? 'active' : ''}" href="${ctx}/home">All</a>
            <c:forEach var="cat" items="${categories}">
                <a class="${selectedCategory == cat ? 'active' : ''}"
                   href="${ctx}/home?category=${cat}">${cat}</a>
            </c:forEach>
        </aside>

        <section class="products">
            <p class="count">${total} product(s)</p>
            <c:choose>
                <c:when test="${empty products}">
                    <div class="empty-state">
                        <p>No products found. Try a different search or category.</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="grid">
                        <c:forEach var="p" items="${products}">
                            <a class="card" href="${ctx}/product?id=${p.id}">
                                <div class="thumb">
                                    <c:choose>
                                        <c:when test="${not empty p.imageUrl}">
                                            <img src="${p.imageUrl}" alt="${p.name}">
                                        </c:when>
                                        <c:otherwise>
                                            <div class="placeholder">${p.name}</div>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                                <div class="card-body">
                                    <span class="category">${p.category}</span>
                                    <h3>${p.name}</h3>
                                    <div class="rating">
                                        ${p.averageRating > 0 ? p.averageRating : '-'}
                                        / 5
                                        (<c:out value="${p.reviewCount}"/> reviews)
                                    </div>
                                    <p class="price"><fmt:formatNumber value="${p.price}" type="currency"
                                                                      currencySymbol="$"/></p>
                                    <c:choose>
                                        <c:when test="${p.inStock}">
                                            <span class="badge in-stock">In stock</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge out-of-stock">Out of stock</span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </a>
                        </c:forEach>
                    </div>

                    <c:if test="${totalPages > 1}">
                        <nav class="pagination" aria-label="Pagination">
                            <c:if test="${page > 1}">
                                <a href="${ctx}/home?page=${page - 1}&q=${keyword}&category=${selectedCategory}"
                                   class="button">&laquo; Prev</a>
                            </c:if>
                            <span>Page ${page} of ${totalPages}</span>
                            <c:if test="${page < totalPages}">
                                <a href="${ctx}/home?page=${page + 1}&q=${keyword}&category=${selectedCategory}"
                                   class="button">Next &raquo;</a>
                            </c:if>
                        </nav>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</main>

<%@ include file="../common/footer.jsp" %>