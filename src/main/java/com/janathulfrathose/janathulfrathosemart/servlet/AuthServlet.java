package com.janathulfrathose.janathulfrathosemart.servlet;

import com.janathulfrathose.janathulfrathosemart.dto.SessionUser;
import com.janathulfrathose.janathulfrathosemart.exception.ValidationException;
import com.janathulfrathose.janathulfrathosemart.model.User;
import com.janathulfrathose.janathulfrathosemart.service.ServiceFactory;
import com.janathulfrathose.janathulfrathosemart.service.UserService;
import com.janathulfrathose.janathulfrathosemart.util.SessionUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Login, registration and logout. */
@WebServlet({"/login", "/register", "/logout"})
public class AuthServlet extends BaseServlet {

    private final UserService userService = ServiceFactory.instance().userService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (request.getRequestURI().endsWith("/logout")) {
            SessionUtil.invalidate(request);
            success(request, "You have been signed out.");
            redirect("/home", request, response);
            return;
        }
        if (SessionUtil.isLoggedIn(request)) {
            redirect(homeFor(currentUser(request)), request, response);
            return;
        }
        String path = request.getRequestURI().substring(request.getContextPath().length());
        String view = path.endsWith("/register") ? "/auth/register.jsp" : "/auth/login.jsp";
        forward(VIEW + view, request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (path.endsWith("/login")) {
            performLogin(request, response);
        } else if (path.endsWith("/register")) {
            performRegister(request, response);
        } else {
            SessionUtil.invalidate(request);
            redirect("/home", request, response);
        }
    }

    private void performLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String email = request.getParameter("email");
            String password = request.getParameter("password");
            User user = userService.authenticate(email, password);
            SessionUtil.regenerate(request);
            SessionUtil.setUser(request, userService.toSessionUser(user));
            success(request, "Welcome back, " + user.getName() + ".");
            redirect(homeFor(userService.toSessionUser(user)), request, response);
        } catch (RuntimeException e) {
            error(request, e.getMessage());
            request.setAttribute("email", request.getParameter("email"));
            forward(VIEW + "/auth/login.jsp", request, response);
        }
    }

    private void performRegister(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String role = request.getParameter("role");
            User user = userService.register(
                    request.getParameter("name"),
                    request.getParameter("email"),
                    request.getParameter("password"),
                    role);
            SessionUtil.regenerate(request);
            SessionUtil.setUser(request, userService.toSessionUser(user));
            success(request, "Your account has been created. Welcome!");
            redirect(homeFor(userService.toSessionUser(user)), request, response);
        } catch (RuntimeException e) {
            error(request, e.getMessage());
            forward(VIEW + "/auth/register.jsp", request, response);
        }
    }

    private String homeFor(SessionUser user) {
        switch (user.getRole()) {
            case SELLER:
                return "/seller/dashboard";
            case ADMIN:
                return "/admin/dashboard";
            default:
                return "/home";
        }
    }
}