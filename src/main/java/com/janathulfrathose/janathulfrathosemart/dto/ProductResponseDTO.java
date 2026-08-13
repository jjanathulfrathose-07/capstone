package com.janathulfrathose.janathulfrathosemart.dto;

import com.janathulfrathose.janathulfrathosemart.model.Product;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Product view used for listings, details and API responses. */
public class ProductResponseDTO {

    private Long id;
    private Long sellerId;
    private String sellerName;
    private String name;
    private String description;
    private BigDecimal price;
    private int stockQty;
    private String category;
    private String imageUrl;
    private LocalDateTime createdAt;

    /** Aggregate rating populated by the review service. */
    private double averageRating;
    private int reviewCount;

    public static ProductResponseDTO from(Product product) {
        ProductResponseDTO dto = new ProductResponseDTO();
        dto.id = product.getId();
        dto.sellerId = product.getSellerId();
        dto.sellerName = product.getSellerName();
        dto.name = product.getName();
        dto.description = product.getDescription();
        dto.price = product.getPrice();
        dto.stockQty = product.getStockQty();
        dto.category = product.getCategory();
        dto.imageUrl = product.getImageUrl();
        dto.createdAt = product.getCreatedAt();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public String getSellerName() {
        return sellerName;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getStockQty() {
        return stockQty;
    }

    public boolean isInStock() {
        return stockQty > 0;
    }

    public String getCategory() {
        return category;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(int reviewCount) {
        this.reviewCount = reviewCount;
    }
}