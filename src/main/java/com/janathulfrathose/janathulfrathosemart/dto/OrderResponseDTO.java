package com.janathulfrathose.janathulfrathosemart.dto;

import com.janathulfrathose.janathulfrathosemart.model.Order;
import com.janathulfrathose.janathulfrathosemart.model.OrderItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Order view for buyers, sellers and admins. */
public class OrderResponseDTO {

    private Long id;
    private Long buyerId;
    private String buyerName;
    private String status;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
    private List<OrderItemDTO> items = new ArrayList<>();

    public static OrderResponseDTO of(Order order) {
        OrderResponseDTO dto = new OrderResponseDTO();
        dto.id = order.getId();
        dto.buyerId = order.getBuyerId();
        dto.buyerName = order.getBuyerName();
        dto.status = order.getStatus().name();
        dto.totalAmount = order.getTotalAmount();
        dto.createdAt = order.getCreatedAt();
        return dto;
    }

    public static OrderResponseDTO of(Order order, List<OrderItem> items) {
        OrderResponseDTO dto = of(order);
        for (OrderItem item : items) {
            dto.items.add(OrderItemDTO.from(item));
        }
        return dto;
    }

    public Long getId() {
        return id;
    }

    public Long getBuyerId() {
        return buyerId;
    }

    public String getBuyerName() {
        return buyerName;
    }

    public String getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<OrderItemDTO> getItems() {
        return items;
    }

    /** A product line inside the order, with the historical price. */
    public static class OrderItemDTO {
        private Long productId;
        private String productName;
        private int quantity;
        private BigDecimal unitPrice;
        private BigDecimal lineTotal;

        static OrderItemDTO from(OrderItem item) {
            OrderItemDTO dto = new OrderItemDTO();
            dto.productId = item.getProductId();
            dto.productName = item.getProductName();
            dto.quantity = item.getQuantity();
            dto.unitPrice = item.getUnitPrice();
            dto.lineTotal = item.getLineTotal();
            return dto;
        }

        public Long getProductId() {
            return productId;
        }

        public String getProductName() {
            return productName;
        }

        public int getQuantity() {
            return quantity;
        }

        public BigDecimal getUnitPrice() {
            return unitPrice;
        }

        public BigDecimal getLineTotal() {
            return lineTotal;
        }
    }
}