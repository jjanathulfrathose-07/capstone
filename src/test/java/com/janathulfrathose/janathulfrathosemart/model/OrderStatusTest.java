package com.janathulfrathose.janathulfrathosemart.model;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderStatusTest {

    @Test
    void pendingCanMoveToConfirmedOrCancelled() {
        assertEquals(Set.of(OrderStatus.CONFIRMED, OrderStatus.CANCELLED), OrderStatus.PENDING.nextAllowed());
    }

    @Test
    void confirmedCanMoveToShippedOrCancelled() {
        assertEquals(Set.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED), OrderStatus.CONFIRMED.nextAllowed());
    }

    @Test
    void shippedCanMoveToDelivered() {
        assertEquals(Set.of(OrderStatus.DELIVERED), OrderStatus.SHIPPED.nextAllowed());
    }

    @Test
    void deliveredAndCancelledAreTerminal() {
        assertTrue(OrderStatus.DELIVERED.nextAllowed().isEmpty());
        assertTrue(OrderStatus.CANCELLED.nextAllowed().isEmpty());
    }

    @Test
    void fromIsCaseInsensitive() {
        assertEquals(OrderStatus.PENDING, OrderStatus.fromString("pending"));
        assertEquals(OrderStatus.DELIVERED, OrderStatus.fromString("DELIVERED"));
    }

    @Test
    void fromRejectsUnknownValues() {
        assertThrows(IllegalArgumentException.class, () -> OrderStatus.fromString("REFUNDED"));
        assertThrows(IllegalArgumentException.class, () -> OrderStatus.fromString(null));
    }
}