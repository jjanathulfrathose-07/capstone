<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="sessionUser" value="${sessionScope.sessionUser}"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>JanathulFrathose Mart</title>
    <link rel="stylesheet" href="${ctx}/assets/css/style.css">
</head>
<body>
<header class="site-header">
    <div class="container">
        <a href="${ctx}/home" class="brand">JanathulFrathose <span>Mart</span></a>
        <nav class="nav">
            <a href="${ctx}/home">Shop</a>
            <c:choose>
                <c:when test="${sessionUser == null}">
                    <a href="${ctx}/login">Sign in</a>
                    <a href="${ctx}/register" class="button primary">Register</a>
                </c:when>
                <c:otherwise>
                    <c:choose>
                        <c:when test="${sessionUser.role == 'SELLER'}">
                            <a href="${ctx}/seller/dashboard">Dashboard</a>
                            <a href="${ctx}/seller/products">Products</a>
                            <a href="${ctx}/seller/orders">Orders</a>
                            <a href="${ctx}/seller/sales">Sales</a>
                        </c:when>
                        <c:when test="${sessionUser.role == 'ADMIN'}">
                            <a href="${ctx}/admin/dashboard">Dashboard</a>
                            <a href="${ctx}/admin/users">Users</a>
                            <a href="${ctx}/admin/products">Products</a>
                            <a href="${ctx}/admin/orders">Orders</a>
                            <a href="${ctx}/admin/reviews">Reviews</a>
                        </c:when>
                        <c:otherwise>
                            <a href="${ctx}/cart">Cart</a>
                            <a href="${ctx}/orders">My Orders</a>
                        </c:otherwise>
                    </c:choose>
                    <span class="nav-user">${sessionUser.name}</span>
                    <a href="${ctx}/logout" class="nav-logout">Sign out</a>
                </c:otherwise>
            </c:choose>
        </nav>
    </div>
</header>

<c:if test="${not empty flashSuccess}">
    <div class="flash success">${flashSuccess}</div>
</c:if>
<c:if test="${not empty flashError}">
    <div class="flash error">${flashError}</div>
</c:if>