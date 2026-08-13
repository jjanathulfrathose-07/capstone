package com.janathulfrathose.janathulfrathosemart.dao.impl;

import com.janathulfrathose.janathulfrathosemart.dao.OrderItemDAO;
import com.janathulfrathose.janathulfrathosemart.model.OrderItem;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** JDBC implementation of {@link OrderItemDAO}. */
public class OrderItemDAOImpl extends AbstractDao implements OrderItemDAO {

    public OrderItemDAOImpl(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public void insert(Connection connection, List<OrderItem> items) {
        String sql = "INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (OrderItem item : items) {
                ps.setLong(1, item.getOrderId());
                ps.setLong(2, item.getProductId());
                ps.setInt(3, item.getQuantity());
                ps.setBigDecimal(4, item.getUnitPrice());
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            throw dbError("Could not insert order items", e);
        }
    }

    @Override
    public List<OrderItem> findByOrderId(long orderId) {
        String sql = "SELECT oi.id, oi.order_id, oi.product_id, p.name AS product_name, "
                + "oi.quantity, oi.unit_price "
                + "FROM order_items oi JOIN products p ON p.id = oi.product_id "
                + "WHERE oi.order_id = ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                List<OrderItem> items = new ArrayList<>();
                while (rs.next()) {
                    items.add(map(rs));
                }
                return items;
            }
        } catch (SQLException e) {
            throw dbError("Could not list order items", e);
        }
    }

    @Override
    public int quantitySoldBySeller(long sellerId) {
        String sql = "SELECT COALESCE(SUM(oi.quantity), 0) FROM order_items oi "
                + "JOIN products p ON p.id = oi.product_id "
                + "JOIN orders o ON o.id = oi.order_id "
                + "WHERE p.seller_id = ? AND o.status <> 'CANCELLED'";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sellerId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw dbError("Could not compute sold quantity for seller", e);
        }
    }

    @Override
    public java.util.List<com.janathulfrathose.janathulfrathosemart.dto.ProductSalesDTO> topProductsBySeller(
            long sellerId, int limit) {
        String sql = "SELECT p.id AS product_id, p.name AS product_name, "
                + "SUM(oi.quantity) AS sold_qty, SUM(oi.quantity * oi.unit_price) AS revenue "
                + "FROM order_items oi "
                + "JOIN products p ON p.id = oi.product_id "
                + "JOIN orders o ON o.id = oi.order_id "
                + "WHERE p.seller_id = ? AND o.status <> 'CANCELLED' "
                + "GROUP BY p.id, p.name ORDER BY sold_qty DESC LIMIT ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sellerId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                java.util.List<com.janathulfrathose.janathulfrathosemart.dto.ProductSalesDTO> rows = new java.util.ArrayList<>();
                while (rs.next()) {
                    rows.add(new com.janathulfrathose.janathulfrathosemart.dto.ProductSalesDTO(
                            rs.getLong("product_id"),
                            rs.getString("product_name"),
                            rs.getInt("sold_qty"),
                            rs.getBigDecimal("revenue")));
                }
                return rows;
            }
        } catch (SQLException e) {
            throw dbError("Could not compute top products for seller", e);
        }
    }

    @Override
    public boolean hasPurchased(long userId, long productId) {
        String sql = "SELECT COUNT(*) FROM order_items oi "
                + "JOIN orders o ON o.id = oi.order_id "
                + "WHERE oi.product_id = ? AND o.buyer_id = ? AND o.status <> 'CANCELLED'";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            ps.setLong(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1) > 0;
            }
        } catch (SQLException e) {
            throw dbError("Could not check purchase history", e);
        }
    }

    @Override
    public BigDecimal revenueBySeller(long sellerId) {
        String sql = "SELECT COALESCE(SUM(oi.quantity * oi.unit_price), 0) FROM order_items oi "
                + "JOIN products p ON p.id = oi.product_id "
                + "JOIN orders o ON o.id = oi.order_id "
                + "WHERE p.seller_id = ? AND o.status <> 'CANCELLED'";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sellerId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        } catch (SQLException e) {
            throw dbError("Could not compute seller revenue", e);
        }
    }

    private OrderItem map(ResultSet rs) throws SQLException {
        OrderItem item = new OrderItem();
        item.setId(rs.getLong("id"));
        item.setOrderId(rs.getLong("order_id"));
        item.setProductId(rs.getLong("product_id"));
        item.setProductName(rs.getString("product_name"));
        item.setQuantity(rs.getInt("quantity"));
        item.setUnitPrice(rs.getBigDecimal("unit_price"));
        return item;
    }
}