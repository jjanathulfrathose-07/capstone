package com.janathulfrathose.janathulfrathosemart.servlet;

import com.janathulfrathose.janathulfrathosemart.dto.AdminDashboardStatsDTO;
import com.janathulfrathose.janathulfrathosemart.exception.AppException;
import com.janathulfrathose.janathulfrathosemart.service.AdminService;
import com.janathulfrathose.janathulfrathosemart.service.ServiceFactory;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Platform-wide metrics API, admin only. */
@WebServlet("/api/v1/admin")
public class ApiAdminServlet extends BaseServlet {

    private final AdminService adminService = ServiceFactory.instance().adminService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            requireUserId(request);
            AdminDashboardStatsDTO stats = new AdminDashboardStatsDTO();
            stats.setTotalUsers(adminService.totalUsers());
            stats.setBuyers(adminService.buyers());
            stats.setSellers(adminService.sellers());
            stats.setTotalProducts(adminService.totalProducts());
            stats.setTotalOrders(adminService.totalOrders());
            stats.setTotalRevenue(adminService.totalRevenue());
            jsonOk(response, stats);
        } catch (AppException e) {
            jsonError(response, e);
        } catch (Unauthenticated e) {
            jsonBadRequest(response, "UNAUTHENTICATED", "Login required.");
        }
    }
}