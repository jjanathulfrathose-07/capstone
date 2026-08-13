package com.janathulfrathose.janathulfrathosemart.service;

import com.janathulfrathose.janathulfrathosemart.config.HikariDataSourceProvider;
import com.janathulfrathose.janathulfrathosemart.dao.CartDAO;
import com.janathulfrathose.janathulfrathosemart.dao.OrderDAO;
import com.janathulfrathose.janathulfrathosemart.dao.OrderItemDAO;
import com.janathulfrathose.janathulfrathosemart.dao.ProductDAO;
import com.janathulfrathose.janathulfrathosemart.exception.AuthorizationException;
import com.janathulfrathose.janathulfrathosemart.exception.DatabaseException;
import com.janathulfrathose.janathulfrathosemart.exception.InsufficientStockException;
import com.janathulfrathose.janathulfrathosemart.exception.NotFoundException;
import com.janathulfrathose.janathulfrathosemart.exception.ValidationException;
import com.janathulfrathose.janathulfrathosemart.model.CartItem;
import com.janathulfrathose.janathulfrathosemart.model.Order;
import com.janathulfrathose.janathulfrathosemart.model.OrderItem;
import com.janathulfrathose.janathulfrathosemart.model.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Place orders and track them. Checkout runs on a single database
 * transaction: if any step (stock check, order/items insert, stock
 * reduction, cart clear) fails, the whole thing rolls back.
 */
public class OrderService {

    private static final Logger LOG = LoggerFactory.getLogger(OrderService.class);

    private final OrderDAO orderDAO;
    private final OrderItemDAO orderItemDAO;
    private final ProductDAO productDAO;
    private final CartDAO cartDAO;

    public OrderService(OrderDAO orderDAO, OrderItemDAO orderItemDAO, ProductDAO productDAO, CartDAO cartDAO) {
        this.orderDAO = orderDAO;
        this.orderItemDAO = orderItemDAO;
        this.productDAO = productDAO;
        this.cartDAO = cartDAO;
    }

    /**
     * Checkout: validates the cart, checks stock, creates the order and its
     * items, reduces stock and clears the cart - atomically. This is a mock
     * payment flow; the "payment confirmed" flag is set by the checkout
     * confirmation step in the UI.
     */
    public Order checkout(long buyerId, boolean mockPaymentConfirmed) {
        if (!mockPaymentConfirmed) {
            throw new ValidationException("Please confirm the mock payment to place your order.");
        }
        List<CartItem> cart = cartDAO.findByUserId(buyerId);
        if (cart.isEmpty()) {
            throw new ValidationException("Your cart is empty.");
        }

        try (Connection conn = HikariDataSourceProvider.get().getConnection()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal total = BigDecimal.ZERO;
                List<OrderItem> items = new ArrayList<>();
                for (CartItem line : cart) {
                    long productId = line.getProductId();
                    int quantity = line.getQuantity();

                    int updated = productDAO.reduceStock(conn, productId, quantity);
                    if (updated == 0) {
                        throw new InsufficientStockException(
                                "Insufficient stock for " + line.getProduct().getName());
                    }
                    BigDecimal unitPrice = line.getProduct().getPrice();
                    total = total.add(unitPrice.multiply(BigDecimal.valueOf(quantity)));

                    OrderItem item = new OrderItem(productId, quantity, unitPrice);
                    item.setProductName(line.getProduct().getName());
                    items.add(item);
                }

                Order order = new Order(buyerId, total);
                order = orderDAO.insert(conn, order);
                final Order savedOrder = order;
                items.forEach(item -> item.setOrderId(savedOrder.getId()));
                orderItemDAO.insert(conn, items);
                cartDAO.clearForUser(conn, buyerId);

                conn.commit();
                LOG.info("Order {} created for buyer {}", order.getId(), buyerId);
                return order;
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not place order", e);
        }
    }

    public Order findById(long orderId) {
        return orderDAO.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found."));
    }

    public List<OrderItem> itemsFor(long orderId) {
        return orderItemDAO.findByOrderId(orderId);
    }

    public List<Order> buyerOrders(long buyerId) {
        return orderDAO.findByBuyer(buyerId);
    }

    public List<Order> sellerOrders(long sellerId) {
        return orderDAO.findBySeller(sellerId);
    }

    /**
     * Applies an allowed order status transition. Illegal moves (e.g. jumping
     * from PENDING straight to DELIVERED) are rejected before touching the DB.
     */
    public void updateStatus(long orderId, long actorId, OrderStatus next) {
        Order order = findById(orderId);
        if (!order.getStatus().nextAllowed().contains(next)) {
            throw new ValidationException("Invalid order status transition: "
                    + order.getStatus() + " -> " + next + ".");
        }
        orderDAO.updateStatus(orderId, next);
        LOG.info("Order {} moved from {} to {} by user {}", orderId, order.getStatus(), next, actorId);
    }

    /** Seller may only act on orders that actually contain their products. */
    public void assertSellerCanSee(long sellerId, long orderId) {
        boolean allowed = orderDAO.findBySeller(sellerId).stream()
                .anyMatch(order -> order.getId() == orderId);
        if (!allowed) {
            throw new AuthorizationException("This order does not involve your products.");
        }
    }
}