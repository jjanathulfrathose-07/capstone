package com.janathulfrathose.janathulfrathosemart.dto;

import java.math.BigDecimal;

/** Platform-wide numbers for the admin dashboard. */
public class AdminDashboardStatsDTO {

    private long totalUsers;
    private long buyers;
    private long sellers;
    private long totalProducts;
    private long totalOrders;
    private BigDecimal totalRevenue = BigDecimal.ZERO;

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getBuyers() {
        return buyers;
    }

    public void setBuyers(long buyers) {
        this.buyers = buyers;
    }

    public long getSellers() {
        return sellers;
    }

    public void setSellers(long sellers) {
        this.sellers = sellers;
    }

    public long getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(long totalProducts) {
        this.totalProducts = totalProducts;
    }

    public long getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(long totalOrders) {
        this.totalOrders = totalOrders;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
}