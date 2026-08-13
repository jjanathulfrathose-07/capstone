package com.janathulfrathose.janathulfrathosemart.service;

import com.janathulfrathose.janathulfrathosemart.dao.OrderItemDAO;
import com.janathulfrathose.janathulfrathosemart.dao.ReviewDAO;
import com.janathulfrathose.janathulfrathosemart.exception.AuthorizationException;
import com.janathulfrathose.janathulfrathosemart.exception.NotFoundException;
import com.janathulfrathose.janathulfrathosemart.exception.ValidationException;
import com.janathulfrathose.janathulfrathosemart.model.Review;
import com.janathulfrathose.janathulfrathosemart.util.InputValidator;

import java.util.List;

/** Reviews and star ratings; only buyers who actually bought a product may review it. */
public class ReviewService {

    private final ReviewDAO reviewDAO;
    private final OrderItemDAO orderItemDAO;

    public ReviewService(ReviewDAO reviewDAO, OrderItemDAO orderItemDAO) {
        this.reviewDAO = reviewDAO;
        this.orderItemDAO = orderItemDAO;
    }

    public Review create(long userId, long productId, String rating, String comment) {
        int stars = InputValidator.requireRating(rating);
        if (!orderItemDAO.hasPurchased(userId, productId)) {
            throw new AuthorizationException("You can only review a product you have ordered.");
        }
        if (reviewDAO.exists(productId, userId)) {
            throw new ValidationException("You have already reviewed this product.");
        }
        String cleanComment = InputValidator.optionalComment(comment);
        return reviewDAO.insert(new Review(productId, userId, stars, cleanComment));
    }

    public List<Review> forProduct(long productId) {
        return reviewDAO.findByProductId(productId);
    }

    public double averageRating(long productId) {
        return reviewDAO.averageRating(productId);
    }

    public long reviewCount(long productId) {
        return reviewDAO.countByProduct(productId);
    }

    public List<Review> all() {
        return reviewDAO.findAll();
    }

    public void delete(long reviewId) {
        if (!reviewDAO.delete(reviewId)) {
            throw new NotFoundException("Review not found.");
        }
    }
}