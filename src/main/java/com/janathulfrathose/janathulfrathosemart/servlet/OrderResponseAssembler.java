package com.janathulfrathose.janathulfrathosemart.servlet;

import com.janathulfrathose.janathulfrathosemart.dto.OrderResponseDTO;
import com.janathulfrathose.janathulfrathosemart.model.Order;
import com.janathulfrathose.janathulfrathosemart.model.OrderItem;

import java.util.List;

/** Builds order response DTOs from an order and its lines. */
public final class OrderResponseAssembler {

    private OrderResponseAssembler() {
    }

    public static OrderResponseDTO empty(Order order) {
        return OrderResponseDTO.of(order);
    }

    public static OrderResponseDTO withItems(Order order, List<OrderItem> items) {
        return OrderResponseDTO.of(order, items);
    }
}