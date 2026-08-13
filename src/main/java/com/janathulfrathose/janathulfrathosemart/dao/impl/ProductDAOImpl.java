package com.janathulfrathose.janathulfrathosemart.dao.impl;

import com.janathulfrathose.janathulfrathosemart.dao.ProductDAO;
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
import java.util.Optional;

/** JDBC implementation of {@link ProductDAO}. */
public class ProductDAOImpl extends AbstractDao implements ProductDAO {

    private static final String SELECT_COLUMNS =
            "SELECT p.id, p.seller_id, u.name AS seller_name, p.name, p.description, "
                    + "p.price, p.stock_qty, p.category, p.image_url, p.created_at "
                    + "FROM products p JOIN users u ON u.id = p.seller_id ";

    public ProductDAOImpl(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public Product insert(Product product) {
        String sql = "INSERT INTO products (seller_id, name, description, price, stock_qty, category, image_url) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindProduct(ps, product);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    product.setId(keys.getLong(1));
                }
            }
            product.setCreatedAt(LocalDateTime.now());
            return product;
        } catch (SQLException e) {
            throw dbError("Could not insert product", e);
        }
    }

    @Override
    public boolean update(Product product) {
        String sql = "UPDATE products SET name = ?, description = ?, price = ?, stock_qty = ?, "
                + "category = ?, image_url = ? WHERE id = ? AND seller_id = ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, product.getName());
            ps.setString(2, product.getDescription());
            ps.setBigDecimal(3, product.getPrice());
            ps.setInt(4, product.getStockQty());
            ps.setString(5, product.getCategory());
            ps.setString(6, product.getImageUrl());
            ps.setLong(7, product.getId());
            ps.setLong(8, product.getSellerId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw dbError("Could not update product", e);
        }
    }

    @Override
    public int delete(long productId, long sellerId) {
        String sql = "DELETE FROM products WHERE id = ? AND seller_id = ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            ps.setLong(2, sellerId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw dbError("Could not delete product", e);
        }
    }

    @Override
    public boolean deleteById(long productId) {
        String sql = "DELETE FROM products WHERE id = ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw dbError("Could not delete product", e);
        }
    }

    @Override
    public Optional<Product> findById(long id) {
        String sql = SELECT_COLUMNS + "WHERE p.id = ?";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw dbError("Could not find product", e);
        }
    }

    @Override
    public List<Product> findBySellerId(long sellerId) {
        String sql = SELECT_COLUMNS + "WHERE p.seller_id = ? ORDER BY p.created_at DESC";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sellerId);
            try (ResultSet rs = ps.executeQuery()) {
                return readAll(rs);
            }
        } catch (SQLException e) {
            throw dbError("Could not list seller products", e);
        }
    }

    @Override
    public List<Product> findAll() {
        String sql = SELECT_COLUMNS + "ORDER BY p.created_at DESC";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return readAll(rs);
        } catch (SQLException e) {
            throw dbError("Could not list products", e);
        }
    }

    @Override
    public List<Product> search(String keyword, String category, int offset, int limit) {
        StringBuilder sql = new StringBuilder(SELECT_COLUMNS);
        List<Object> params = new ArrayList<>();
        appendFilters(sql, keyword, category, params);
        sql.append(" ORDER BY p.created_at DESC LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);

        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                return readAll(rs);
            }
        } catch (SQLException e) {
            throw dbError("Could not search products", e);
        }
    }

    @Override
    public long countSearch(String keyword, String category) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM products p JOIN users u ON u.id = p.seller_id");
        List<Object> params = new ArrayList<>();
        appendFilters(sql, keyword, category, params);

        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw dbError("Could not count products", e);
        }
    }

    @Override
    public long countAll() {
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM products");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException e) {
            throw dbError("Could not count products", e);
        }
    }

    @Override
    public long countActiveBySellerId(long sellerId) {
        String sql = "SELECT COUNT(*) FROM products WHERE seller_id = ? AND stock_qty > 0";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sellerId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw dbError("Could not count active seller products", e);
        }
    }

    @Override
    public List<Product> findLowStockBySeller(long sellerId, int threshold) {
        String sql = SELECT_COLUMNS + "WHERE p.seller_id = ? AND p.stock_qty <= ? ORDER BY p.stock_qty ASC";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sellerId);
            ps.setInt(2, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                List<Product> products = new ArrayList<>();
                while (rs.next()) {
                    products.add(map(rs));
                }
                return products;
            }
        } catch (SQLException e) {
            throw dbError("Could not list low-stock products", e);
        }
    }

    @Override
    public long countBySellerId(long sellerId) {
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM products WHERE seller_id = ?")) {
            ps.setLong(1, sellerId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw dbError("Could not count seller products", e);
        }
    }

    @Override
    public int reduceStock(Connection connection, long productId, int quantity) {
        try (PreparedStatement ps = connection.prepareStatement(
                "UPDATE products SET stock_qty = stock_qty - ? WHERE id = ? AND stock_qty >= ?")) {
            ps.setInt(1, quantity);
            ps.setLong(2, productId);
            ps.setInt(3, quantity);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw dbError("Could not reduce stock", e);
        }
    }

    private void appendFilters(StringBuilder sql, String keyword, String category, List<Object> params) {
        String trimmed = keyword == null ? "" : keyword.trim();
        boolean hasKeyword = !trimmed.isEmpty();
        boolean hasCategory = category != null && !category.isBlank();
        if (hasKeyword || hasCategory) {
            sql.append(" WHERE ");
        }
        if (hasKeyword) {
            sql.append("(LOWER(p.name) LIKE ? OR LOWER(p.description) LIKE ? OR LOWER(p.category) LIKE ?)");
            String like = "%" + trimmed.toLowerCase() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (hasCategory) {
            if (hasKeyword) {
                sql.append(" AND ");
            }
            sql.append("p.category = ?");
            params.add(category);
        }
    }

    private void bindProduct(PreparedStatement ps, Product product) throws SQLException {
        ps.setLong(1, product.getSellerId());
        ps.setString(2, product.getName());
        ps.setString(3, product.getDescription());
        ps.setBigDecimal(4, product.getPrice());
        ps.setInt(5, product.getStockQty());
        ps.setString(6, product.getCategory());
        ps.setString(7, product.getImageUrl());
    }

    private List<Product> readAll(ResultSet rs) throws SQLException {
        List<Product> products = new ArrayList<>();
        while (rs.next()) {
            products.add(map(rs));
        }
        return products;
    }

    private Product map(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getLong("id"));
        product.setSellerId(rs.getLong("seller_id"));
        product.setSellerName(rs.getString("seller_name"));
        product.setName(rs.getString("name"));
        product.setDescription(rs.getString("description"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setStockQty(rs.getInt("stock_qty"));
        product.setCategory(rs.getString("category"));
        product.setImageUrl(rs.getString("image_url"));
        product.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        return product;
    }
}