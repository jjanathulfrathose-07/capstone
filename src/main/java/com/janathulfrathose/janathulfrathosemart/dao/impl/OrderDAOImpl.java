package com.janathulfrathose.janathulfrathosemart.dao.impl;

import com.janathulfrathose.janathulfrathosemart.dao.OrderDAO;
import com.janathulfrathose.janathulfrathosemart.model.Order;
import com.janathulfrathose.janathulfrathosemart.model.OrderStatus;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** JDBC implementation of {@link OrderDAO}. */
public class OrderDAOImpl extends AbstractDao implements OrderDAO {

    private static final String SELECT_COLUMNS =
            "SELECT o.id, o.buyer_id, u.name AS buyer_name, o.status, o.total_amount, o.created_at "
                    + "FROM orders o JOIN users u ON u.id = o.buyer_id ";

    public OrderDAOImpl(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public Order insert(Connection connection, Order order) {
        String sql = "INSERT INTO orders (buyer_id, status, total_amount) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, order.getBuyerId());
            ps.setString(2, order.getStatus().name());
            ps.setBigDecimal(3, order.getTotalAmount());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    order.setId(keys.getLong(1));
                }
            }
            order.setCreatedAt(LocalDateTime.now());
            return order;
        } catch (SQLException e) {
            throw dbError("Could not insert order", e);
        }
    }

    @Override
    public Optional<Order> findById(long id) {
        String sql = SELECT_COLUMNS + "WHERE o.id = ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw dbError("Could not find order", e);
        }
    }

    @Override
    public List<Order> findByBuyer(long buyerId) {
        String sql = SELECT_COLUMNS + "WHERE o.buyer_id = ? ORDER BY o.created_at DESC";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, buyerId);
            try (ResultSet rs = ps.executeQuery()) {
                return readAll(rs);
            }
        } catch (SQLException e) {
            throw dbError("Could not list buyer orders", e);
        }
    }

    @Override
    public List<Order> findBySeller(long sellerId) {
        String sql = "SELECT DISTINCT o.id, o.buyer_id, u.name AS buyer_name, o.status, o.total_amount, o.created_at "
                + "FROM orders o "
                + "JOIN order_items oi ON oi.order_id = o.id "
                + "JOIN products p ON p.id = oi.product_id "
                + "JOIN users u ON u.id = o.buyer_id "
                + "WHERE p.seller_id = ? ORDER BY o.created_at DESC";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sellerId);
            try (ResultSet rs = ps.executeQuery()) {
                return readAll(rs);
            }
        } catch (SQLException e) {
            throw dbError("Could not list seller orders", e);
        }
    }

    @Override
    public List<Order> findAll() {
        String sql = SELECT_COLUMNS + "ORDER BY o.created_at DESC";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return readAll(rs);
        } catch (SQLException e) {
            throw dbError("Could not list orders", e);
        }
    }

    @Override
    public long countAll() {
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM orders");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException e) {
            throw dbError("Could not count orders", e);
        }
    }

    @Override
    public long countByStatus(OrderStatus status) {
        String sql = "SELECT COUNT(*) FROM orders WHERE status = ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw dbError("Could not count orders by status", e);
        }
    }

    @Override
    public java.math.BigDecimal sumTotalRevenue() {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE status <> 'CANCELLED'";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getBigDecimal(1);
        } catch (SQLException e) {
            throw dbError("Could not sum order revenue", e);
        }
    }

    @Override
    public long countBySeller(long sellerId) {
        String sql = "SELECT COUNT(DISTINCT o.id) FROM orders o "
                + "JOIN order_items oi ON oi.order_id = o.id "
                + "JOIN products p ON p.id = oi.product_id WHERE p.seller_id = ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sellerId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw dbError("Could not count seller orders", e);
        }
    }

    @Override
    public long countBySellerAndStatus(long sellerId, OrderStatus status) {
        String sql = "SELECT COUNT(DISTINCT o.id) FROM orders o "
                + "JOIN order_items oi ON oi.order_id = o.id "
                + "JOIN products p ON p.id = oi.product_id "
                + "WHERE p.seller_id = ? AND o.status = ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sellerId);
            ps.setString(2, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw dbError("Could not count seller orders by status", e);
        }
    }

    @Override
    public boolean updateStatus(long orderId, OrderStatus newStatus) {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus.name());
            ps.setLong(2, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw dbError("Could not update order status", e);
        }
    }

    private List<Order> readAll(ResultSet rs) throws SQLException {
        List<Order> orders = new ArrayList<>();
        while (rs.next()) {
            orders.add(map(rs));
        }
        return orders;
    }

    private Order map(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getLong("id"));
        order.setBuyerId(rs.getLong("buyer_id"));
        order.setBuyerName(rs.getString("buyer_name"));
        order.setStatus(OrderStatus.fromString(rs.getString("status")));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        return order;
    }
}