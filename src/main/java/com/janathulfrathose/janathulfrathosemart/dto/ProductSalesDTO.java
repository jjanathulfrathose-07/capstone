package com.janathulfrathose.janathulfrathosemart.dto;

import java.math.BigDecimal;

/** Aggregated sales figure for one product (seller sales analytics). */
public class ProductSalesDTO {

    private long productId;
    private String productName;
    private int quantitySold;
    private BigDecimal revenue;

    public ProductSalesDTO() {
    }

    public ProductSalesDTO(long productId, String productName, int quantitySold, BigDecimal revenue) {
        this.productId = productId;
        this.productName = productName;
        this.quantitySold = quantitySold;
        this.revenue = revenue;
    }

    public long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantitySold() {
        return quantitySold;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }
}