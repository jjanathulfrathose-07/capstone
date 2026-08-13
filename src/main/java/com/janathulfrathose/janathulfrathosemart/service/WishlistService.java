package com.janathulfrathose.janathulfrathosemart.service;

import com.janathulfrathose.janathulfrathosemart.dao.ProductDAO;
import com.janathulfrathose.janathulfrathosemart.dao.WishlistDAO;
import com.janathulfrathose.janathulfrathosemart.exception.NotFoundException;
import com.janathulfrathose.janathulfrathosemart.model.Product;
import com.janathulfrathose.janathulfrathosemart.model.WishlistItem;

import java.util.List;

/** Buyer wishlist: save products you may buy later. */
public class WishlistService {

    private final WishlistDAO wishlistDAO;
    private final ProductDAO productDAO;

    public WishlistService(WishlistDAO wishlistDAO, ProductDAO productDAO) {
        this.wishlistDAO = wishlistDAO;
        this.productDAO = productDAO;
    }

    public void add(long userId, long productId) {
        Product product = productDAO.findById(productId)
                .orElseThrow(() -> new NotFoundException("This product is no longer available."));
        if (!wishlistDAO.exists(userId, productId)) {
            wishlistDAO.add(userId, product.getId());
        }
    }

    public void remove(long userId, long productId) {
        wishlistDAO.remove(userId, productId);
    }

    public List<WishlistItem> list(long userId) {
        return wishlistDAO.findByUserId(userId);
    }

    public long count(long userId) {
        return wishlistDAO.countByUser(userId);
    }

    public boolean exists(long userId, long productId) {
        return wishlistDAO.exists(userId, productId);
    }
}