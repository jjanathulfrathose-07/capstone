package com.janathulfrathose.janathulfrathosemart.dao.impl;

import com.janathulfrathose.janathulfrathosemart.dao.WishlistDAO;
import com.janathulfrathose.janathulfrathosemart.model.Product;
import com.janathulfrathose.janathulfrathosemart.model.WishlistItem;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** JDBC implementation of {@link WishlistDAO}. */
public class WishlistDAOImpl extends AbstractDao implements WishlistDAO {

    public WishlistDAOImpl(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public void add(long userId, long productId) {
        if (exists(userId, productId)) {
            return;
        }
        String sql = "INSERT INTO wishlist_items (user_id, product_id) VALUES (?, ?)";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw dbError("Could not add wishlist item", e);
        }
    }

    @Override
    public void remove(long userId, long productId) {
        String sql = "DELETE FROM wishlist_items WHERE user_id = ? AND product_id = ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw dbError("Could not remove wishlist item", e);
        }
    }

    @Override
    public boolean exists(long userId, long productId) {
        String sql = "SELECT COUNT(*) FROM wishlist_items WHERE user_id = ? AND product_id = ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1) > 0;
            }
        } catch (SQLException e) {
            throw dbError("Could not check wishlist item", e);
        }
    }

    @Override
    public List<WishlistItem> findByUserId(long userId) {
        String sql = "SELECT w.id, w.user_id, w.product_id, w.created_at, "
                + "p.name, p.description, p.price, p.stock_qty, p.category, p.image_url, p.seller_id, "
                + "u.name AS seller_name, p.created_at AS product_created_at "
                + "FROM wishlist_items w "
                + "JOIN products p ON p.id = w.product_id "
                + "JOIN users u ON u.id = p.seller_id "
                + "WHERE w.user_id = ? ORDER BY w.created_at DESC";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<WishlistItem> items = new ArrayList<>();
                while (rs.next()) {
                    WishlistItem item = new WishlistItem();
                    item.setId(rs.getLong("id"));
                    item.setUserId(rs.getLong("user_id"));
                    item.setProductId(rs.getLong("product_id"));
                    item.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));

                    Product product = new Product();
                    product.setId(rs.getLong("product_id"));
                    product.setSellerId(rs.getLong("seller_id"));
                    product.setSellerName(rs.getString("seller_name"));
                    product.setName(rs.getString("name"));
                    product.setDescription(rs.getString("description"));
                    product.setPrice(rs.getBigDecimal("price"));
                    product.setStockQty(rs.getInt("stock_qty"));
                    product.setCategory(rs.getString("category"));
                    product.setImageUrl(rs.getString("image_url"));
                    product.setCreatedAt(rs.getObject("product_created_at", LocalDateTime.class));
                    item.setProduct(product);
                    items.add(item);
                }
                return items;
            }
        } catch (SQLException e) {
            throw dbError("Could not list wishlist items", e);
        }
    }

    @Override
    public long countByUser(long userId) {
        String sql = "SELECT COUNT(*) FROM wishlist_items WHERE user_id = ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw dbError("Could not count wishlist items", e);
        }
    }
}