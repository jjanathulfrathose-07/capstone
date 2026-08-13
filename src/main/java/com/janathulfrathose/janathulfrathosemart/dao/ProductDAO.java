package com.janathulfrathose.janathulfrathosemart.dao;

import com.janathulfrathose.janathulfrathosemart.model.Product;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

/** Persistence for product listings. */
public interface ProductDAO {

    Product insert(Product product);

    boolean update(Product product);

    /**
     * Deletes a product only if it belongs to the given seller.
     * Returns how many rows were affected (0 means the product does not
     * exist or is not owned by that seller).
     */
    int delete(long productId, long sellerId);

    /** Admin moderation: removes a product regardless of owner. */
    boolean deleteById(long productId);

    Optional<Product> findById(long id);

    /** Seller identity comes from the caller, never from the web client. */
    List<Product> findBySellerId(long sellerId);

    List<Product> findAll();

    List<Product> search(String keyword, String category, int offset, int limit);

    long countSearch(String keyword, String category);

    long countAll();

    long countBySellerId(long sellerId);

    long countActiveBySellerId(long sellerId);

    List<Product> findLowStockBySeller(long sellerId, int threshold);

    /**
     * Deducts stock atomically within the caller's transaction.
     * Returns the number of rows updated; 0 means not enough stock,
     * which the checkout uses to prevent overselling.
     */
    int reduceStock(Connection connection, long productId, int quantity);
}