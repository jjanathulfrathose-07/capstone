package com.janathulfrathose.janathulfrathosemart.servlet;

import com.janathulfrathose.janathulfrathosemart.dto.SessionUser;
import com.janathulfrathose.janathulfrathosemart.exception.AppException;
import com.janathulfrathose.janathulfrathosemart.util.JsonUtil;
import com.janathulfrathose.janathulfrathosemart.util.SessionUtil;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Shared behaviour for every servlet: JSP forwarding, flash messages,
 * JSON/error responses and session helpers.
 */
public abstract class BaseServlet extends HttpServlet {

    protected static final String VIEW = "/WEB-INF/views";

    // ---- session helpers -------------------------------------------------

    protected SessionUser currentUser(HttpServletRequest request) {
        return SessionUtil.currentUser(request);
    }

    protected long requireUserId(HttpServletRequest request) {
        SessionUser user = currentUser(request);
        if (user == null) {
            throw new Unauthenticated();
        }
        return user.getId();
    }

    // ---- JSP forwarding ---------------------------------------------------

    protected void forward(String jsp, HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        applyFlash(request);
        try {
            request.getRequestDispatcher(jsp).forward(request, response);
        } catch (Exception e) {
            throw new IOException("Could not render " + jsp, e);
        }
    }

    /** Moves one-shot flash messages from the session into request scope. */
    private void applyFlash(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        move(session, request, "flashSuccess");
        move(session, request, "flashError");
    }

    private void move(HttpSession session, HttpServletRequest request, String key) {
        Object value = session.getAttribute(key);
        if (value != null) {
            request.setAttribute(key, value);
            session.removeAttribute(key);
        }
    }

    protected void redirect(String path, HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }

    // ---- flash messages ---------------------------------------------------

    protected void success(HttpServletRequest request, String message) {
        request.getSession(true).setAttribute("flashSuccess", message);
    }

    protected void error(HttpServletRequest request, String message) {
        request.getSession(true).setAttribute("flashError", message);
    }

    // ---- JSON -------------------------------------------------------------

    protected void jsonOk(HttpServletResponse response, Object data) throws IOException {
        writeJson(response, HttpServletResponse.SC_OK,
                com.janathulfrathose.janathulfrathosemart.dto.ApiResponse.success(data));
    }

    protected void jsonCreated(HttpServletResponse response, Object data) throws IOException {
        writeJson(response, HttpServletResponse.SC_CREATED,
                com.janathulfrathose.janathulfrathosemart.dto.ApiResponse.success(data));
    }

    protected void jsonError(HttpServletResponse response, AppException e) throws IOException {
        writeJson(response, e.httpStatus(),
                com.janathulfrathose.janathulfrathosemart.dto.ApiResponse.error(e.getErrorCode(), e.getMessage()));
    }

    protected void jsonBadRequest(HttpServletResponse response, String code, String message) throws IOException {
        writeJson(response, HttpServletResponse.SC_BAD_REQUEST,
                com.janathulfrathose.janathulfrathosemart.dto.ApiResponse.error(code, message));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void writeJson(HttpServletResponse response, int status, com.janathulfrathose.janathulfrathosemart.dto.ApiResponse body)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json; charset=UTF-8");
        response.getWriter().write(JsonUtil.toJson(body));
    }

    /** Signature exception: no valid session. */
    protected static final class Unauthenticated extends RuntimeException {
        Unauthenticated() {
            super("No session.");
        }
    }

    // ---- JSON helpers -----------------------------------------------------

    protected static java.util.Map<String, Object> mapOf(String key, Object value) {
        java.util.Map<String, Object> map = new java.util.LinkedHashMap<>();
        map.put(key, value);
        return map;
    }
}