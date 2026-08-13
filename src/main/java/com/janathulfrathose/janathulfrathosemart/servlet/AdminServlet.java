package com.janathulfrathose.janathulfrathosemart.servlet;

import com.janathulfrathose.janathulfrathosemart.dto.AdminDashboardStatsDTO;
import com.janathulfrathose.janathulfrathosemart.dto.OrderResponseDTO;
import com.janathulfrathose.janathulfrathosemart.dto.ProductResponseDTO;
import com.janathulfrathose.janathulfrathosemart.dto.ReviewResponseDTO;
import com.janathulfrathose.janathulfrathosemart.dto.SessionUser;
import com.janathulfrathose.janathulfrathosemart.dto.UserResponseDTO;
import com.janathulfrathose.janathulfrathosemart.model.Order;
import com.janathulfrathose.janathulfrathosemart.service.AdminService;
import com.janathulfrathose.janathulfrathosemart.service.OrderService;
import com.janathulfrathose.janathulfrathosemart.service.ProductService;
import com.janathulfrathose.janathulfrathosemart.service.ReviewService;
import com.janathulfrathose.janathulfrathosemart.service.ServiceFactory;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.stream.Collectors;

/** Admin area: platform overview, users, orders, products and reviews. */
@WebServlet("/admin/*")
public class AdminServlet extends BaseServlet {

    private final AdminService adminService = ServiceFactory.instance().adminService();
    private final OrderService orderService = ServiceFactory.instance().orderService();
    private final ReviewService reviewService = ServiceFactory.instance().reviewService();
    private final ProductAssembler assembler = new ProductAssembler(ServiceFactory.instance().reviewService());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String action = actionOf(request);
        switch (action) {
            case "dashboard":
                dashboard(request);
                forward(VIEW + "/admin/dashboard.jsp", request, response);
                break;
            case "users":
                request.setAttribute("users", adminService.allUsers().stream()
                        .map(UserResponseDTO::from).collect(Collectors.toList()));
                forward(VIEW + "/admin/users.jsp", request, response);
                break;
            case "orders":
                request.setAttribute("orders", adminService.allOrders().stream()
                        .map(order -> OrderResponseAssembler.withItems(order, orderService.itemsFor(order.getId())))
                        .collect(Collectors.toList()));
                forward(VIEW + "/admin/orders.jsp", request, response);
                break;
            case "products":
                request.setAttribute("products", assembler.assembleAll(adminService.allProducts()));
                forward(VIEW + "/admin/products.jsp", request, response);
                break;
            case "reviews":
                request.setAttribute("reviews", adminService.allReviews().stream()
                        .map(ReviewResponseDTO::from).collect(Collectors.toList()));
                forward(VIEW + "/admin/reviews.jsp", request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/admin/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String action = actionOf(request);
        try {
            switch (action) {
                case "product-delete":
                    ServiceFactory.instance().productService().deleteAny(idOf(request));
                    success(request, "Product removed.");
                    break;
                case "review-delete":
                    reviewService.delete(idOf(request));
                    success(request, "Review removed.");
                    break;
                case "order-status":
                    orderService.updateStatus(idOf(request), currentUser(request).getId(),
                            com.janathulfrathose.janathulfrathosemart.model.OrderStatus.fromString(
                                    request.getParameter("status")));
                    success(request, "Order status updated.");
                    break;
                default:
                    error(request, "Unknown action.");
            }
        } catch (RuntimeException e) {
            error(request, e.getMessage());
        }
        redirect("/admin/" + (request.getParameter("returnTo") == null ? "dashboard" : request.getParameter("returnTo")),
                request, response);
    }

    private void dashboard(HttpServletRequest request) {
        AdminDashboardStatsDTO stats = new AdminDashboardStatsDTO();
        stats.setTotalUsers(adminService.totalUsers());
        stats.setBuyers(adminService.buyers());
        stats.setSellers(adminService.sellers());
        stats.setTotalProducts(adminService.totalProducts());
        stats.setTotalOrders(adminService.totalOrders());
        stats.setTotalRevenue(adminService.totalRevenue());
        request.setAttribute("stats", stats);
        request.setAttribute("recentOrders", adminService.allOrders().stream()
                .limit(8)
                .map(OrderResponseAssembler::empty)
                .collect(Collectors.toList()));
    }

    private String actionOf(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        String prefix = "/admin/";
        if (path.equals("/admin") || path.equals(prefix)) {
            return "dashboard";
        }
        return path.substring(prefix.length());
    }

    private long idOf(HttpServletRequest request) {
        try {
            return Long.parseLong(request.getParameter("id"));
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}