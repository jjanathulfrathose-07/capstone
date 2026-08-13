package com.janathulfrathose.janathulfrathosemart.service;

import com.janathulfrathose.janathulfrathosemart.dao.UserDAO;
import com.janathulfrathose.janathulfrathosemart.dto.SessionUser;
import com.janathulfrathose.janathulfrathosemart.exception.AuthenticationException;
import com.janathulfrathose.janathulfrathosemart.exception.NotFoundException;
import com.janathulfrathose.janathulfrathosemart.exception.ValidationException;
import com.janathulfrathose.janathulfrathosemart.model.User;
import com.janathulfrathose.janathulfrathosemart.model.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserDAO userDAO;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userDAO);
    }

    @Test
    void registerCreatesBuyerWithBcryptedPassword() {
        when(userDAO.findByEmail("buyer@example.com")).thenReturn(Optional.empty());
        when(userDAO.insert(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(42L);
            return u;
        });

        User user = userService.register("Alice", "buyer@example.com", "secret123", "BUYER");

        assertEquals(UserRole.BUYER, user.getRole());
        assertEquals(42L, user.getId());
        assertEquals("Alice", user.getName());
        org.junit.jupiter.api.Assertions.assertFalse(user.getPasswordHash().equals("secret123"));
        org.junit.jupiter.api.Assertions.assertTrue(user.getPasswordHash().startsWith("$2a$"));
    }

    @Test
    void registerRejectsDuplicateEmail() {
        User existing = new User("Bob", "buyer@example.com", "hash", UserRole.BUYER);
        when(userDAO.findByEmail("buyer@example.com")).thenReturn(Optional.of(existing));

        assertThrows(ValidationException.class,
                () -> userService.register("Alice", "buyer@example.com", "secret123", "BUYER"));

        verify(userDAO, never()).insert(any());
    }

    @Test
    void registerRejectsAdminRole() {
        assertThrows(ValidationException.class,
                () -> userService.register("Hacker", "h@example.com", "secret123", "ADMIN"));
        verify(userDAO, never()).findByEmail(any());
        verify(userDAO, never()).insert(any());
    }

    @Test
    void registerRejectsUnknownRole() {
        assertThrows(ValidationException.class,
                () -> userService.register("Alice", "a@example.com", "secret123", "ROOT"));
    }

    @Test
    void authenticateReturnsUserForValidCredentials() {
        User stored = new User("Alice", "alice@example.com",
                org.mindrot.jbcrypt.BCrypt.hashpw("password123", org.mindrot.jbcrypt.BCrypt.gensalt()),
                UserRole.SELLER);
        when(userDAO.findByEmail("alice@example.com")).thenReturn(Optional.of(stored));

        User result = userService.authenticate("alice@example.com", "password123");

        assertEquals("Alice", result.getName());
    }

    @Test
    void authenticateRejectsWrongPassword() {
        User stored = new User("Alice", "alice@example.com",
                org.mindrot.jbcrypt.BCrypt.hashpw("correct", org.mindrot.jbcrypt.BCrypt.gensalt()),
                UserRole.SELLER);
        when(userDAO.findByEmail("alice@example.com")).thenReturn(Optional.of(stored));

        assertThrows(AuthenticationException.class,
                () -> userService.authenticate("alice@example.com", "wrong"));
    }

    @Test
    void authenticateRejectsUnknownEmail() {
        when(userDAO.findByEmail("nobody@example.com")).thenReturn(Optional.empty());

        assertThrows(AuthenticationException.class,
                () -> userService.authenticate("nobody@example.com", "whatever"));
    }

    @Test
    void toSessionUserStripsCredentials() {
        User user = new User("Alice", "alice@example.com", "super-secret-hash", UserRole.BUYER);
        SessionUser sessionUser = userService.toSessionUser(user);
        assertEquals("alice@example.com", sessionUser.getEmail());
        assertEquals(UserRole.BUYER, sessionUser.getRole());
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(userDAO.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> userService.findById(99L));
    }
}