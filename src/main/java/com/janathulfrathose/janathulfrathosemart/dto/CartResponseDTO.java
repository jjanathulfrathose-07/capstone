package com.janathulfrathose.janathulfrathosemart.dto;

import com.janathulfrathose.janathulfrathosemart.model.CartItem;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Cart payload: the lines plus the running total. */
public class CartResponseDTO {

    private List<CartLineDTO> items = new ArrayList<>();
    private BigDecimal total = BigDecimal.ZERO;

    public static CartResponseDTO of(List<CartItem> items) {
        CartResponseDTO dto = new CartResponseDTO();
        for (CartItem item : items) {
            dto.items.add(CartLineDTO.from(item));
        }
        for (CartItem item : items) {
            dto.total = dto.total.add(item.getLineTotal());
        }
        return dto;
    }

    public List<CartLineDTO> getItems() {
        return items;
    }

    public BigDecimal getTotal() {
        return total;
    }

    /** One cart line including product and subtotal. */
    public static class CartLineDTO {
        private Long cartId;
        private Long productId;
        private String productName;
        private String imageUrl;
        private BigDecimal price;
        private int quantity;
        private int stockQty;
        private BigDecimal subtotal;

        static CartLineDTO from(CartItem item) {
            CartLineDTO dto = new CartLineDTO();
            dto.cartId = item.getId();
            dto.productId = item.getProductId();
            dto.productName = item.getProduct().getName();
            dto.imageUrl = item.getProduct().getImageUrl();
            dto.price = item.getProduct().getPrice();
            dto.quantity = item.getQuantity();
            dto.stockQty = item.getProduct().getStockQty();
            dto.subtotal = item.getLineTotal();
            return dto;
        }

        public Long getCartId() {
            return cartId;
        }

        public Long getProductId() {
            return productId;
        }

        public String getProductName() {
            return productName;
        }

        public String getImageUrl() {
            return imageUrl;
        }

        public BigDecimal getPrice() {
            return price;
        }

        public int getQuantity() {
            return quantity;
        }

        public int getStockQty() {
            return stockQty;
        }

        public BigDecimal getSubtotal() {
            return subtotal;
        }
    }
}