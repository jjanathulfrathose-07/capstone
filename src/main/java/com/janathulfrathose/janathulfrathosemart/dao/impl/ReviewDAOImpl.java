package com.janathulfrathose.janathulfrathosemart.dao.impl;

import com.janathulfrathose.janathulfrathosemart.dao.ReviewDAO;
import com.janathulfrathose.janathulfrathosemart.model.Review;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** JDBC implementation of {@link ReviewDAO}. */
public class ReviewDAOImpl extends AbstractDao implements ReviewDAO {

    private static final String SELECT_COLUMNS =
            "SELECT r.id, r.product_id, r.user_id, u.name AS user_name, r.rating, r.comment, r.created_at "
                    + "FROM reviews r JOIN users u ON u.id = r.user_id ";

    public ReviewDAOImpl(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public Review insert(Review review) {
        String sql = "INSERT INTO reviews (product_id, user_id, rating, comment) VALUES (?, ?, ?, ?)";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, review.getProductId());
            ps.setLong(2, review.getUserId());
            ps.setInt(3, review.getRating());
            ps.setString(4, review.getComment());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    review.setId(keys.getLong(1));
                }
            }
            review.setCreatedAt(LocalDateTime.now());
            return review;
        } catch (SQLException e) {
            throw dbError("Could not insert review", e);
        }
    }

    @Override
    public List<Review> findByProductId(long productId) {
        String sql = SELECT_COLUMNS + "WHERE r.product_id = ? ORDER BY r.created_at DESC";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return readAll(rs);
            }
        } catch (SQLException e) {
            throw dbError("Could not list reviews", e);
        }
    }

    @Override
    public double averageRating(long productId) {
        String sql = "SELECT AVG(rating) FROM reviews WHERE product_id = ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                double avg = rs.getDouble(1);
                return rs.wasNull() ? 0.0 : avg;
            }
        } catch (SQLException e) {
            throw dbError("Could not compute average rating", e);
        }
    }

    @Override
    public long countByProduct(long productId) {
        String sql = "SELECT COUNT(*) FROM reviews WHERE product_id = ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw dbError("Could not count reviews", e);
        }
    }

    @Override
    public boolean exists(long productId, long userId) {
        String sql = "SELECT COUNT(*) FROM reviews WHERE product_id = ? AND user_id = ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            ps.setLong(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1) > 0;
            }
        } catch (SQLException e) {
            throw dbError("Could not check for existing review", e);
        }
    }

    @Override
    public List<Review> findAll() {
        String sql = SELECT_COLUMNS + "ORDER BY r.created_at DESC";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return readAll(rs);
        } catch (SQLException e) {
            throw dbError("Could not list all reviews", e);
        }
    }

    @Override
    public boolean delete(long reviewId) {
        String sql = "DELETE FROM reviews WHERE id = ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, reviewId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw dbError("Could not delete review", e);
        }
    }

    private List<Review> readAll(ResultSet rs) throws SQLException {
        List<Review> reviews = new ArrayList<>();
        while (rs.next()) {
            Review review = new Review();
            review.setId(rs.getLong("id"));
            review.setProductId(rs.getLong("product_id"));
            review.setUserId(rs.getLong("user_id"));
            review.setUserName(rs.getString("user_name"));
            review.setRating(rs.getInt("rating"));
            review.setComment(rs.getString("comment"));
            review.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
            reviews.add(review);
        }
        return reviews;
    }
}