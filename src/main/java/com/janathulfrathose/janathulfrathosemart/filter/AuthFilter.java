package com.janathulfrathose.janathulfrathosemart.filter;

import com.janathulfrathose.janathulfrathosemart.dto.SessionUser;
import com.janathulfrathose.janathulfrathosemart.model.UserRole;
import com.janathulfrathose.janathulfrathosemart.util.SessionUtil;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Guards every request. Routes that need a session are refused (401/redirect),
 * and role-scoped areas (seller, admin) reject the wrong roles (403).
 */
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String path = request.getRequestURI().substring(request.getContextPath().length());
        boolean get = "GET".equals(request.getMethod()) || "HEAD".equals(request.getMethod());

        Require requirement = requirementFor(path, get);
        if (requirement == Require.NONE) {
            chain.doFilter(request, response);
            return;
        }

        SessionUser user = SessionUtil.currentUser(request);
        if (user == null) {
            reject(request, response, "login", "Please sign in to continue.");
            return;
        }
        if (requirement == Require.ANY) {
            chain.doFilter(request, response);
            return;
        }

        boolean roleMatches = switch (requirement) {
            case SELLER -> user.getRole() == UserRole.SELLER;
            case ADMIN -> user.getRole() == UserRole.ADMIN;
            case BUYER -> user.getRole() == UserRole.BUYER;
            default -> true;
        };
        if (!roleMatches) {
            reject(request, response, "home", "You do not have access to that area.");
            return;
        }
        chain.doFilter(request, response);
    }

    private void reject(HttpServletRequest request, HttpServletResponse response,
                        String redirectPath, String message) throws IOException {
        boolean api = request.getRequestURI().contains("/api/");
        if (api) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"success\":false,\"error\":{\"code\":\"UNAUTHENTICATED\",\"message\":\""
                            + message.replace("\"", "'") + "\"}}");
            return;
        }
        request.getSession(true).setAttribute("flashError", message);
        response.sendRedirect(request.getContextPath() + "/" + redirectPath);
    }

    private Require requirementFor(String path, boolean get) {
        if (path.equals("/") || path.equals("/home") || path.equals("/shop")
                || path.startsWith("/product") || path.equals("/login") || path.equals("/register")
                || path.startsWith("/assets") || path.equals("/error")
                || path.startsWith("/api/v1/products") || path.startsWith("/api/v1/auth")) {
            return Require.NONE;
        }
        if (path.startsWith("/seller") || path.startsWith("/api/v1/seller")) {
            return Require.SELLER;
        }
        if (path.startsWith("/admin") || path.startsWith("/api/v1/admin")) {
            return Require.ADMIN;
        }
        if (path.startsWith("/api/v1/reviews") && get) {
            return Require.NONE;
        }
        if (path.startsWith("/cart") || path.startsWith("/checkout") || path.startsWith("/orders")
                || path.startsWith("/api/v1/cart") || path.startsWith("/api/v1/orders")
                || path.startsWith("/api/v1/wishlist") || path.startsWith("/api/v1/reviews")
                || path.startsWith("/product-new-review")) {
            return Require.BUYER;
        }
        if (path.startsWith("/api/")) {
            return Require.ANY;
        }
        return Require.ANY;
    }

    private enum Require {
        NONE, ANY, BUYER, SELLER, ADMIN
    }
}