package com.janathulfrathose.janathulfrathosemart.util;

import com.janathulfrathose.janathulfrathosemart.dto.SessionUser;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * Session helpers. The session holds only a {@link SessionUser} (id, name,
 * email, role) - never credentials.
 */
public final class SessionUtil {

    public static final String USER_KEY = "sessionUser";
    public static final String CSRF_KEY = "csrfToken";

    private SessionUtil() {
    }

    public static SessionUser currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (SessionUser) session.getAttribute(USER_KEY);
    }

    public static boolean isLoggedIn(HttpServletRequest request) {
        return currentUser(request) != null;
    }

    /** Regenerates the session id to prevent session fixation after login. */
    public static void regenerate(HttpServletRequest request) {
        HttpSession oldSession = request.getSession(false);
        if (oldSession == null) {
            request.getSession(true);
            return;
        }
        Object user = oldSession.getAttribute(USER_KEY);
        oldSession.invalidate();
        HttpSession newSession = request.getSession(true);
        if (user != null) {
            newSession.setAttribute(USER_KEY, user);
        }
    }

    public static void setUser(HttpServletRequest request, SessionUser user) {
        request.getSession(true).setAttribute(USER_KEY, user);
    }

    public static void invalidate(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}