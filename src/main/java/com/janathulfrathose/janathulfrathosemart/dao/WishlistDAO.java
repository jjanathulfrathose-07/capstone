package com.janathulfrathose.janathulfrathosemart.dao;

import com.janathulfrathose.janathulfrathosemart.model.WishlistItem;

import java.util.List;

/** Persistence for buyer wishlists (optional feature). */
public interface WishlistDAO {

    void add(long userId, long productId);

    void remove(long userId, long productId);

    boolean exists(long userId, long productId);

    List<WishlistItem> findByUserId(long userId);

    long countByUser(long userId);
}