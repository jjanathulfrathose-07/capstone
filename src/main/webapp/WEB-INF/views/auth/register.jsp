<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="../common/header.jsp" %>

<main class="container">
    <h1>Create an account</h1>
    <p class="muted">Already registered? <a href="${ctx}/login">Sign in</a>.</p>

    <form action="${ctx}/register" method="post" class="auth-form">
        <input type="hidden" name="_csrf" value="${csrfToken}">
        <label for="name">Full name</label>
        <input type="text" id="name" name="name" required minlength="2">
        <label for="email">Email</label>
        <input type="email" id="email" name="email" required>
        <label for="password">Password</label>
        <input type="password" id="password" name="password" required minlength="6">
        <label for="role">I want to</label>
        <select id="role" name="role">
            <option value="BUYER">Buy products</option>
            <option value="SELLER">Sell products</option>
        </select>
        <button type="submit" class="button primary">Register</button>
    </form>
</main>

<%@ include file="../common/footer.jsp" %>