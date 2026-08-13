package com.janathulfrathose.janathulfrathosemart.servlet;

import com.janathulfrathose.janathulfrathosemart.dto.SellerDashboardStatsDTO;
import com.janathulfrathose.janathulfrathosemart.exception.AppException;
import com.janathulfrathose.janathulfrathosemart.model.OrderStatus;
import com.janathulfrathose.janathulfrathosemart.service.SalesService;
import com.janathulfrathose.janathulfrathosemart.service.ServiceFactory;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Seller dashboard metrics API. */
@WebServlet("/api/v1/seller")
public class ApiSellerServlet extends BaseServlet {

    private final SalesService salesService = ServiceFactory.instance().salesService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long sellerId = requireUserId(request);
            SellerDashboardStatsDTO stats = new SellerDashboardStatsDTO();
            stats.setTotalProducts(salesService.productCount(sellerId));
            stats.setActiveProducts(salesService.activeProductCount(sellerId));
            stats.setTotalOrders(salesService.orderCount(sellerId));
            stats.setPendingOrders(salesService.orderCountByStatus(sellerId, OrderStatus.PENDING));
            stats.setConfirmedOrders(salesService.orderCountByStatus(sellerId, OrderStatus.CONFIRMED));
            stats.setShippedOrders(salesService.orderCountByStatus(sellerId, OrderStatus.SHIPPED));
            stats.setDeliveredOrders(salesService.orderCountByStatus(sellerId, OrderStatus.DELIVERED));
            stats.setRevenue(salesService.revenue(sellerId));
            stats.setLowStockProducts(salesService.lowStockProducts(sellerId, 5));
            jsonOk(response, stats);
        } catch (AppException e) {
            jsonError(response, e);
        } catch (Unauthenticated e) {
            jsonBadRequest(response, "UNAUTHENTICATED", "Login required.");
        }
    }
}