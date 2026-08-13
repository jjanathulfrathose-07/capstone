<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="../common/header.jsp" %>

<main class="container narrow">
    <div class="empty-state">
        <h1>Oops, something went wrong</h1>
        <c:choose>
            <c:when test="${pageContext.errorData.statusCode == 404}">
                <p>The page you are looking for does not exist.</p>
            </c:when>
            <c:when test="${pageContext.errorData.statusCode == 403}">
                <p>You do not have permission to view this page.</p>
            </c:when>
            <c:otherwise>
                <p>The server ran into an unexpected problem. Please try again.</p>
            </c:otherwise>
        </c:choose>
        <a href="${ctx}/home" class="button primary">Back to home</a>
    </div>
</main>

<%@ include file="../common/footer.jsp" %>