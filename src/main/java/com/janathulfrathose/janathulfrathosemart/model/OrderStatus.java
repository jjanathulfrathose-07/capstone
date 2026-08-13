package com.janathulfrathose.janathulfrathosemart.model;

import java.util.EnumSet;
import java.util.Set;

/** Order lifecycle. Only transitions listed in {@link #nextAllowed()} are valid. */
public enum OrderStatus {
    PENDING,
    CONFIRMED,
    SHIPPED,
    DELIVERED,
    CANCELLED;

    /**
     * Returns the set of statuses that can legally follow this one.
     * CANCELLED is a terminal state and DELIVERED is a terminal success state.
     */
    public Set<OrderStatus> nextAllowed() {
        switch (this) {
            case PENDING:
                return EnumSet.of(CONFIRMED, CANCELLED);
            case CONFIRMED:
                return EnumSet.of(SHIPPED, CANCELLED);
            case SHIPPED:
                return EnumSet.of(DELIVERED);
            default:
                return EnumSet.noneOf(OrderStatus.class);
        }
    }

    public static OrderStatus fromString(String value) {
        for (OrderStatus status : values()) {
            if (status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown order status: " + value);
    }
}