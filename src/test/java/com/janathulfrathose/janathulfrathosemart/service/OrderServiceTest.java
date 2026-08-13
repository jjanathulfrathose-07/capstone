package com.janathulfrathose.janathulfrathosemart.service;

import com.janathulfrathose.janathulfrathosemart.dao.CartDAO;
import com.janathulfrathose.janathulfrathosemart.dao.OrderDAO;
import com.janathulfrathose.janathulfrathosemart.dao.OrderItemDAO;
import com.janathulfrathose.janathulfrathosemart.dao.ProductDAO;
import com.janathulfrathose.janathulfrathosemart.exception.AuthorizationException;
import com.janathulfrathose.janathulfrathosemart.exception.NotFoundException;
import com.janathulfrathose.janathulfrathosemart.exception.ValidationException;
import com.janathulfrathose.janathulfrathosemart.model.CartItem;
import com.janathulfrathose.janathulfrathosemart.model.Order;
import com.janathulfrathose.janathulfrathosemart.model.OrderStatus;
import com.janathulfrathose.janathulfrathosemart.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderDAO orderDAO;

    @Mock
    private OrderItemDAO orderItemDAO;

    @Mock
    private ProductDAO productDAO;

    @Mock
    private CartDAO cartDAO;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderDAO, orderItemDAO, productDAO, cartDAO);
    }

    private Order order(long id, long buyerId, OrderStatus status) {
        Order o = new Order();
        o.setId(id);
        o.setBuyerId(buyerId);
        o.setStatus(status);
        o.setTotalAmount(BigDecimal.TEN);
        return o;
    }

    @Test
    void checkoutRejectsUnconfirmedPayment() {
        assertThrows(ValidationException.class,
                () -> orderService.checkout(1L, false));
        verify(cartDAO, never()).findByUserId(anyLong());
    }

    @Test
    void checkoutRejectsEmptyCart() {
        when(cartDAO.findByUserId(1L)).thenReturn(new ArrayList<>());
        assertThrows(ValidationException.class,
                () -> orderService.checkout(1L, true));
    }

    @Test
    void updateStatusRejectsIllegalTransition() {
        when(orderDAO.findById(1L)).thenReturn(Optional.of(order(1L, 5L, OrderStatus.PENDING)));

        assertThrows(ValidationException.class,
                () -> orderService.updateStatus(1L, 2L, OrderStatus.DELIVERED));
        verify(orderDAO, never()).updateStatus(anyLong(), any(OrderStatus.class));
    }

    @Test
    void updateStatusAllowsLegalTransition() {
        when(orderDAO.findById(1L)).thenReturn(Optional.of(order(1L, 5L, OrderStatus.PENDING)));

        orderService.updateStatus(1L, 2L, OrderStatus.CONFIRMED);

        verify(orderDAO).updateStatus(1L, OrderStatus.CONFIRMED);
    }

    @Test
    void assertSellerCanSeeThrowsWhenOrderHasNoOwnProducts() {
        Order other = order(9L, 5L, OrderStatus.PENDING);
        when(orderDAO.findBySeller(2L)).thenReturn(List.of(other));

        assertThrows(AuthorizationException.class, () -> orderService.assertSellerCanSee(2L, 1L));
    }

    @Test
    void assertSellerCanSeePassesWhenOrderContainsSellerProducts() {
        Order own = order(1L, 5L, OrderStatus.PENDING);
        when(orderDAO.findBySeller(2L)).thenReturn(List.of(own));

        orderService.assertSellerCanSee(2L, 1L);
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(orderDAO.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> orderService.findById(1L));
    }

    @Test
    void buyerOrdersDelegates() {
        when(orderDAO.findByBuyer(5L)).thenReturn(List.of(order(1L, 5L, OrderStatus.PENDING)));
        List<Order> orders = orderService.buyerOrders(5L);
        assertEquals(1, orders.size());
    }
}