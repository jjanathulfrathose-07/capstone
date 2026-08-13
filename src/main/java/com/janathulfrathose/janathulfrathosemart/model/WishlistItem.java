package com.janathulfrathose.janathulfrathosemart.model;

import java.time.LocalDateTime;

/** A saved product on a buyer's wishlist (optional feature). */
public class WishlistItem {

    private Long id;
    private Long userId;
    private Long productId;
    private LocalDateTime createdAt;

    /** Populated by DAO joins for display. */
    private Product product;

    public WishlistItem() {
    }

    public WishlistItem(Long userId, Long productId) {
        this.userId = userId;
        this.productId = productId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }
}