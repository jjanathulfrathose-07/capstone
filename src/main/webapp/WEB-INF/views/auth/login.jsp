<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="../common/header.jsp" %>

<main class="container">
    <h1>Sign in</h1>
    <p class="muted">New here? <a href="${ctx}/register">Create an account</a>.</p>

    <form action="${ctx}/login" method="post" class="auth-form">
        <input type="hidden" name="_csrf" value="${csrfToken}">
        <label for="email">Email</label>
        <input type="email" id="email" name="email" required value="${email}">
        <label for="password">Password</label>
        <input type="password" id="password" name="password" required>
        <button type="submit" class="button primary">Sign in</button>
    </form>
</main>

<%@ include file="../common/footer.jsp" %>