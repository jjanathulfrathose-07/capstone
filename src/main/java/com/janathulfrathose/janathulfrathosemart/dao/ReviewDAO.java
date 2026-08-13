package com.janathulfrathose.janathulfrathosemart.dao;

import com.janathulfrathose.janathulfrathosemart.model.Review;

import java.util.List;

/** Persistence for product reviews and ratings. */
public interface ReviewDAO {

    Review insert(Review review);

    List<Review> findByProductId(long productId);

    /** Average rating (0.0 when no reviews yet). */
    double averageRating(long productId);

    long countByProduct(long productId);

    boolean exists(long productId, long userId);

    List<Review> findAll();

    boolean delete(long reviewId);
}