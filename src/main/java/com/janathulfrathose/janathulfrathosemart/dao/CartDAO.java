package com.janathulfrathose.janathulfrathosemart.dao;

import com.janathulfrathose.janathulfrathosemart.model.CartItem;

import java.sql.Connection;
import java.util.List;

/** Persistence for buyer shopping carts. */
public interface CartDAO {

    /** Adds a product to the cart, or bumps the quantity if already present. */
    void addItem(CartItem item);

    void updateQuantity(long cartItemId, long userId, int quantity);

    void removeItem(long cartItemId, long userId);

    CartItem find(long userId, long productId);

    List<CartItem> findByUserId(long userId);

    void clearForUser(Connection connection, long userId);

    long countByUser(long userId);
}