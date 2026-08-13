package com.janathulfrathose.janathulfrathosemart.dao;

import com.janathulfrathose.janathulfrathosemart.model.User;
import com.janathulfrathose.janathulfrathosemart.model.UserRole;

import java.util.List;
import java.util.Optional;

/** Persistence for user accounts. */
public interface UserDAO {

    User insert(User user);

    Optional<User> findByEmail(String email);

    Optional<User> findById(long id);

    List<User> findAll();

    long countAll();

    long countByRole(UserRole role);
}