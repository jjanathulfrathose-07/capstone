package com.janathulfrathose.janathulfrathosemart.service;

import com.janathulfrathose.janathulfrathosemart.dao.OrderDAO;
import com.janathulfrathose.janathulfrathosemart.dao.OrderItemDAO;
import com.janathulfrathose.janathulfrathosemart.dao.ProductDAO;
import com.janathulfrathose.janathulfrathosemart.dto.ProductSalesDTO;
import com.janathulfrathose.janathulfrathosemart.model.OrderStatus;
import com.janathulfrathose.janathulfrathosemart.model.Product;

import java.math.BigDecimal;
import java.util.List;

/** Aggregated numbers and sales analytics for a seller's dashboard. */
public class SalesService {

    private final ProductDAO productDAO;
    private final OrderDAO orderDAO;
    private final OrderItemDAO orderItemDAO;

    public SalesService(ProductDAO productDAO, OrderDAO orderDAO, OrderItemDAO orderItemDAO) {
        this.productDAO = productDAO;
        this.orderDAO = orderDAO;
        this.orderItemDAO = orderItemDAO;
    }

    public long productCount(long sellerId) {
        return productDAO.countBySellerId(sellerId);
    }

    public long activeProductCount(long sellerId) {
        return productDAO.countActiveBySellerId(sellerId);
    }

    public long lowStockCount(long sellerId, int threshold) {
        return productDAO.findLowStockBySeller(sellerId, threshold).size();
    }

    public List<Product> lowStockProducts(long sellerId, int threshold) {
        return productDAO.findLowStockBySeller(sellerId, threshold);
    }

    public long orderCount(long sellerId) {
        return orderDAO.countBySeller(sellerId);
    }

    public long orderCountByStatus(long sellerId, OrderStatus status) {
        return orderDAO.countBySellerAndStatus(sellerId, status);
    }

    public BigDecimal revenue(long sellerId) {
        return orderItemDAO.revenueBySeller(sellerId);
    }

    public int unitsSold(long sellerId) {
        return orderItemDAO.quantitySoldBySeller(sellerId);
    }

    public List<ProductSalesDTO> topProducts(long sellerId, int limit) {
        return orderItemDAO.topProductsBySeller(sellerId, limit);
    }
}