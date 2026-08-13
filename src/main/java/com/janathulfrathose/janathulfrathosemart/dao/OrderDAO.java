package com.janathulfrathose.janathulfrathosemart.dao;

import com.janathulfrathose.janathulfrathosemart.model.Order;
import com.janathulfrathose.janathulfrathosemart.model.OrderStatus;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

/** Persistence for purchase orders. */
public interface OrderDAO {

    /** Creates the order inside the caller's transaction and returns it with its id. */
    Order insert(Connection connection, Order order);

    Optional<Order> findById(long id);

    List<Order> findByBuyer(long buyerId);

    /** Orders that contain at least one product sold by the given seller. */
    List<Order> findBySeller(long sellerId);

    List<Order> findAll();

    long countAll();

    long countByStatus(OrderStatus status);

    /** Total revenue across all non-cancelled orders. */
    java.math.BigDecimal sumTotalRevenue();

    long countBySeller(long sellerId);

    long countBySellerAndStatus(long sellerId, OrderStatus status);

    /**
     * Transitions the order status in a safe, validated way.
     * The service layer verifies old/new are a legal pair before calling.
     */
    boolean updateStatus(long orderId, OrderStatus newStatus);
}