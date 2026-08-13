package com.janathulfrathose.janathulfrathosemart.servlet;

import com.janathulfrathose.janathulfrathosemart.dto.SessionUser;
import com.janathulfrathose.janathulfrathosemart.exception.AppException;
import com.janathulfrathose.janathulfrathosemart.model.User;
import com.janathulfrathose.janathulfrathosemart.service.ServiceFactory;
import com.janathulfrathose.janathulfrathosemart.service.UserService;
import com.janathulfrathose.janathulfrathosemart.util.SessionUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Auth API: register, login, logout and current session. */
@WebServlet("/api/v1/auth")
public class ApiAuthServlet extends BaseServlet {

    private final UserService userService = ServiceFactory.instance().userService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        SessionUser user = currentUser(request);
        jsonOk(response, user);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String action = request.getParameter("action");
        try {
            if ("register".equals(action)) {
                User user = userService.register(
                        request.getParameter("name"),
                        request.getParameter("email"),
                        request.getParameter("password"),
                        request.getParameter("role"));
                login(request, user);
                jsonCreated(response, userService.toSessionUser(user));
            } else if ("login".equals(action)) {
                User user = userService.authenticate(
                        request.getParameter("email"),
                        request.getParameter("password"));
                login(request, user);
                jsonOk(response, userService.toSessionUser(user));
            } else if ("logout".equals(action)) {
                SessionUtil.invalidate(request);
                jsonOk(response, mapOf("loggedOut", true));
            } else {
                jsonBadRequest(response, "VALIDATION_ERROR", "Unknown auth action.");
            }
        } catch (AppException e) {
            jsonError(response, e);
        }
    }

    private void login(HttpServletRequest request, User user) {
        SessionUtil.regenerate(request);
        SessionUtil.setUser(request, userService.toSessionUser(user));
    }
}