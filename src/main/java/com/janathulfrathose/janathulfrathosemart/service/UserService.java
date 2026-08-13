package com.janathulfrathose.janathulfrathosemart.service;

import com.janathulfrathose.janathulfrathosemart.dao.UserDAO;
import com.janathulfrathose.janathulfrathosemart.dto.SessionUser;
import com.janathulfrathose.janathulfrathosemart.exception.AuthenticationException;
import com.janathulfrathose.janathulfrathosemart.exception.NotFoundException;
import com.janathulfrathose.janathulfrathosemart.exception.ValidationException;
import com.janathulfrathose.janathulfrathosemart.model.User;
import com.janathulfrathose.janathulfrathosemart.model.UserRole;
import com.janathulfrathose.janathulfrathosemart.util.InputValidator;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

/** Registration, login and account lookup. */
public class UserService {

    private final UserDAO userDAO;

    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /**
     * Registers a new buyer or seller. Admin is never registerable here; the
     * admin account is created via seed data only.
     */
    public User register(String name, String email, String password, String role) {
        String cleanName = InputValidator.requireName(name);
        String cleanEmail = InputValidator.requireEmail(email);
        InputValidator.requirePassword(password);

        UserRole userRole;
        try {
            userRole = UserRole.fromString(role);
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Role must be BUYER or SELLER.");
        }
        if (userRole == UserRole.ADMIN) {
            throw new ValidationException("Administrator accounts cannot be registered.");
        }
        if (userDAO.findByEmail(cleanEmail).isPresent()) {
            throw new ValidationException("An account with this email already exists.");
        }

        User user = new User(cleanName, cleanEmail, BCrypt.hashpw(password, BCrypt.gensalt(10)), userRole);
        return userDAO.insert(user);
    }

    /** Verifies credentials and returns the user, or throws an authentication error. */
    public User authenticate(String email, String password) {
        String cleanEmail = InputValidator.requireEmail(email);
        Optional<User> found = userDAO.findByEmail(cleanEmail);
        if (found.isEmpty() || !BCrypt.checkpw(password, found.get().getPasswordHash())) {
            throw new AuthenticationException("Invalid email or password.");
        }
        return found.get();
    }

    public SessionUser toSessionUser(User user) {
        return new SessionUser(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    public User findById(long id) {
        return userDAO.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found."));
    }
}