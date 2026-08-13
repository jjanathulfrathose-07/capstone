package com.janathulfrathose.janathulfrathosemart.dto;

import com.janathulfrathose.janathulfrathosemart.model.Review;

import java.time.LocalDateTime;

/** Review data shown on product pages and admin screens. */
public class ReviewResponseDTO {

    private Long id;
    private Long productId;
    private Long userId;
    private String userName;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;

    public static ReviewResponseDTO from(Review review) {
        ReviewResponseDTO dto = new ReviewResponseDTO();
        dto.id = review.getId();
        dto.productId = review.getProductId();
        dto.userId = review.getUserId();
        dto.userName = review.getUserName();
        dto.rating = review.getRating();
        dto.comment = review.getComment();
        dto.createdAt = review.getCreatedAt();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}