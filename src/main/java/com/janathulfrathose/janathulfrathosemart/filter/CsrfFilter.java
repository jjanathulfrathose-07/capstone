package com.janathulfrathose.janathulfrathosemart.filter;

import com.janathulfrathose.janathulfrathosemart.util.SessionUtil;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * CSRF defence. Every session gets a random token on first request; it is
 * exposed as the request attribute "csrfToken" and every state-changing POST
 * must echo it back via the "_csrf" form field or the "X-CSRF-Token" header.
 * A mismatching or missing token is rejected with 403.
 */
public class CsrfFilter implements Filter {

    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String method = request.getMethod();
        if (method.equals("GET") || method.equals("HEAD")) {
            HttpSession session = request.getSession(true);
            String token = (String) session.getAttribute(SessionUtil.CSRF_KEY);
            if (token == null) {
                token = newToken();
                session.setAttribute(SessionUtil.CSRF_KEY, token);
            }
            request.setAttribute("csrfToken", token);
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession(false);
        String expected = session == null ? null : (String) session.getAttribute(SessionUtil.CSRF_KEY);
        String actual = request.getHeader("X-CSRF-Token");
        if (actual == null || actual.isBlank()) {
            actual = request.getParameter("_csrf");
        }
        if (expected == null || actual == null || !expected.equals(actual)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"success\":false,\"error\":{\"code\":\"FORBIDDEN\","
                            + "\"message\":\"Invalid or expired security token. Please refresh and try again.\"}}");
            return;
        }
        chain.doFilter(request, response);
    }

    private static String newToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}