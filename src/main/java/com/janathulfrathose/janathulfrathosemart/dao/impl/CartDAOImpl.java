package com.janathulfrathose.janathulfrathosemart.dao.impl;

import com.janathulfrathose.janathulfrathosemart.dao.CartDAO;
import com.janathulfrathose.janathulfrathosemart.model.CartItem;
import com.janathulfrathose.janathulfrathosemart.model.Product;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** JDBC implementation of {@link CartDAO}. */
public class CartDAOImpl extends AbstractDao implements CartDAO {

    public CartDAOImpl(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public void addItem(CartItem item) {
        CartItem existing = find(item.getUserId(), item.getProductId());
        if (existing == null) {
            String sql = "INSERT INTO cart_items (user_id, product_id, quantity) VALUES (?, ?, ?)";
            try (Connection conn = connection();
                 PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setLong(1, item.getUserId());
                ps.setLong(2, item.getProductId());
                ps.setInt(3, item.getQuantity());
                ps.executeUpdate();
            } catch (SQLException e) {
                throw dbError("Could not add cart item", e);
            }
        } else {
            updateQuantity(existing.getId(), item.getUserId(), existing.getQuantity() + item.getQuantity());
        }
    }

    @Override
    public void updateQuantity(long cartItemId, long userId, int quantity) {
        String sql = "UPDATE cart_items SET quantity = ? WHERE id = ? AND user_id = ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setLong(2, cartItemId);
            ps.setLong(3, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw dbError("Could not update cart quantity", e);
        }
    }

    @Override
    public void removeItem(long cartItemId, long userId) {
        String sql = "DELETE FROM cart_items WHERE id = ? AND user_id = ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, cartItemId);
            ps.setLong(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw dbError("Could not remove cart item", e);
        }
    }

    @Override
    public CartItem find(long userId, long productId) {
        String sql = "SELECT id, user_id, product_id, quantity FROM cart_items WHERE user_id = ? AND product_id = ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                CartItem item = new CartItem();
                item.setId(rs.getLong("id"));
                item.setUserId(rs.getLong("user_id"));
                item.setProductId(rs.getLong("product_id"));
                item.setQuantity(rs.getInt("quantity"));
                return item;
            }
        } catch (SQLException e) {
            throw dbError("Could not find cart item", e);
        }
    }

    @Override
    public List<CartItem> findByUserId(long userId) {
        String sql = "SELECT c.id, c.user_id, c.product_id, c.quantity, "
                + "p.name, p.description, p.price, p.stock_qty, p.category, p.image_url, p.seller_id, "
                + "u.name AS seller_name, p.created_at "
                + "FROM cart_items c "
                + "JOIN products p ON p.id = c.product_id "
                + "JOIN users u ON u.id = p.seller_id "
                + "WHERE c.user_id = ? ORDER BY c.id";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<CartItem> items = new ArrayList<>();
                while (rs.next()) {
                    items.add(map(rs));
                }
                return items;
            }
        } catch (SQLException e) {
            throw dbError("Could not list cart items", e);
        }
    }

    @Override
    public void clearForUser(Connection connection, long userId) {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM cart_items WHERE user_id = ?")) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw dbError("Could not clear cart", e);
        }
    }

    @Override
    public long countByUser(long userId) {
        String sql = "SELECT COUNT(*) FROM cart_items WHERE user_id = ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw dbError("Could not count cart items", e);
        }
    }

    private CartItem map(ResultSet rs) throws SQLException {
        CartItem item = new CartItem();
        item.setId(rs.getLong("id"));
        item.setUserId(rs.getLong("user_id"));
        item.setProductId(rs.getLong("product_id"));
        item.setQuantity(rs.getInt("quantity"));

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
        product.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        item.setProduct(product);
        return item;
    }
}