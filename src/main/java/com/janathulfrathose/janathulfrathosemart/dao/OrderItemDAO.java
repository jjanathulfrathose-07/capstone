package com.janathulfrathose.janathulfrathosemart.dao;

import com.janathulfrathose.janathulfrathosemart.model.OrderItem;

import java.sql.Connection;
import java.util.List;

/** Persistence for the product lines inside orders. */
public interface OrderItemDAO {

    /** Inserts all lines inside the caller's transaction. */
    void insert(Connection connection, List<OrderItem> items);

    List<OrderItem> findByOrderId(long orderId);

    /** Whether the user has an active (non-cancelled) order containing the product. */
    boolean hasPurchased(long userId, long productId);

    /** Revenue attributable to a seller's products across all orders. */
    java.math.BigDecimal revenueBySeller(long sellerId);

    /** Total units of a seller's products sold across all orders. */
    int quantitySoldBySeller(long sellerId);

    /** Per-product sales for a seller, best sellers first. */
    java.util.List<com.janathulfrathose.janathulfrathosemart.dto.ProductSalesDTO> topProductsBySeller(
            long sellerId, int limit);
}