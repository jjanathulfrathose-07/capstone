package com.janathulfrathose.janathulfrathosemart.service;

import com.janathulfrathose.janathulfrathosemart.dao.CartDAO;
import com.janathulfrathose.janathulfrathosemart.dao.ProductDAO;
import com.janathulfrathose.janathulfrathosemart.exception.InsufficientStockException;
import com.janathulfrathose.janathulfrathosemart.exception.NotFoundException;
import com.janathulfrathose.janathulfrathosemart.model.CartItem;
import com.janathulfrathose.janathulfrathosemart.model.Product;
import com.janathulfrathose.janathulfrathosemart.util.InputValidator;

import java.util.List;

/** Buyer shopping cart operations, always scoped to the authenticated buyer. */
public class CartService {

    private final CartDAO cartDAO;
    private final ProductDAO productDAO;

    public CartService(CartDAO cartDAO, ProductDAO productDAO) {
        this.cartDAO = cartDAO;
        this.productDAO = productDAO;
    }

    public void add(long userId, long productId, int quantity) {
        Product product = productDAO.findById(productId)
                .orElseThrow(() -> new NotFoundException("This product is no longer available."));
        CartItem existing = cartDAO.find(userId, productId);
        int target = existing == null ? quantity : existing.getQuantity() + quantity;
        if (target > product.getStockQty()) {
            throw new InsufficientStockException(
                    "Only " + product.getStockQty() + " units are currently available.");
        }
        cartDAO.addItem(new CartItem(userId, productId, quantity));
    }

    public void updateQuantity(long userId, long cartItemId, int quantity) {
        CartItem item = cartDAO.findByUserId(userId).stream()
                .filter(i -> i.getId() == cartItemId)
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Cart item not found."));
        if (quantity > item.getProduct().getStockQty()) {
            throw new InsufficientStockException(
                    "Only " + item.getProduct().getStockQty() + " units are currently available.");
        }
        cartDAO.updateQuantity(cartItemId, userId, quantity);
    }

    public void remove(long userId, long cartItemId) {
        cartDAO.removeItem(cartItemId, userId);
    }

    public void clear(long userId) {
        cartDAO.findByUserId(userId).forEach(item -> cartDAO.removeItem(item.getId(), userId));
    }

    public List<CartItem> getCart(long userId) {
        return cartDAO.findByUserId(userId);
    }

    public long count(long userId) {
        return cartDAO.countByUser(userId);
    }
}