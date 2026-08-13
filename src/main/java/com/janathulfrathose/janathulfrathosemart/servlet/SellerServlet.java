package com.janathulfrathose.janathulfrathosemart.servlet;

import com.janathulfrathose.janathulfrathosemart.dto.OrderResponseDTO;
import com.janathulfrathose.janathulfrathosemart.dto.ProductResponseDTO;
import com.janathulfrathose.janathulfrathosemart.dto.SellerDashboardStatsDTO;
import com.janathulfrathose.janathulfrathosemart.dto.SessionUser;
import com.janathulfrathose.janathulfrathosemart.exception.AppException;
import com.janathulfrathose.janathulfrathosemart.model.Category;
import com.janathulfrathose.janathulfrathosemart.model.Order;
import com.janathulfrathose.janathulfrathosemart.model.OrderStatus;
import com.janathulfrathose.janathulfrathosemart.model.Product;
import com.janathulfrathose.janathulfrathosemart.service.OrderService;
import com.janathulfrathose.janathulfrathosemart.service.ProductService;
import com.janathulfrathose.janathulfrathosemart.service.SalesService;
import com.janathulfrathose.janathulfrathosemart.service.ServiceFactory;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Seller area: dashboard, product management and order fulfilment.
 * The seller id always comes from the session - never from the form.
 */
@WebServlet("/seller/*")
public class SellerServlet extends BaseServlet {

    private static final int LOW_STOCK_THRESHOLD = 5;

    private final ProductService productService = ServiceFactory.instance().productService();
    private final OrderService orderService = ServiceFactory.instance().orderService();
    private final SalesService salesService = ServiceFactory.instance().salesService();
    private final ProductAssembler assembler = new ProductAssembler(ServiceFactory.instance().reviewService());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String action = actionOf(request);
        SessionUser user = currentUser(request);
        if (user == null) {
            redirect("/login", request, response);
            return;
        }
        switch (action) {
            case "dashboard":
                dashboard(request, user);
                forward(VIEW + "/seller/dashboard.jsp", request, response);
                break;
            case "products":
                products(request, user);
                forward(VIEW + "/seller/products.jsp", request, response);
                break;
            case "product-new":
                newProduct(request, user);
                forward(VIEW + "/seller/product-form.jsp", request, response);
                break;
            case "product-edit":
                editProduct(request, user);
                forward(VIEW + "/seller/product-form.jsp", request, response);
                break;
            case "orders":
                orders(request, user);
                forward(VIEW + "/seller/orders.jsp", request, response);
                break;
            case "sales":
                sales(request, user);
                forward(VIEW + "/seller/sales.jsp", request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/seller/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String action = actionOf(request);
        SessionUser user = currentUser(request);
        if (user == null) {
            redirect("/login", request, response);
            return;
        }
        try {
            switch (action) {
                case "product-create":
                    productService.create(user.getId(),
                            request.getParameter("name"),
                            request.getParameter("description"),
                            request.getParameter("price"),
                            request.getParameter("stockQty"),
                            request.getParameter("category"),
                            request.getParameter("imageUrl"));
                    success(request, "Product published!");
                    break;
                case "product-update": {
                    long productId = idOf(request);
                    productService.update(user.getId(), productId,
                            request.getParameter("name"),
                            request.getParameter("description"),
                            request.getParameter("price"),
                            request.getParameter("stockQty"),
                            request.getParameter("category"),
                            request.getParameter("imageUrl"));
                    success(request, "Product updated!");
                    break;
                }
                case "product-delete":
                    productService.delete(user.getId(), idOf(request));
                    success(request, "Product deleted.");
                    break;
                case "order-status": {
                    OrderStatus next = OrderStatus.fromString(request.getParameter("status"));
                    long orderId = idOf(request);
                    orderService.assertSellerCanSee(user.getId(), orderId);
                    orderService.updateStatus(orderId, user.getId(), next);
                    success(request, "Order status updated to " + next.name() + ".");
                    break;
                }
                default:
                    error(request, "Unknown action.");
            }
        } catch (RuntimeException e) {
            error(request, e.getMessage());
        }
        redirect("/seller/" + (request.getParameter("returnTo") == null ? "dashboard" : request.getParameter("returnTo")),
                request, response);
    }

    private void dashboard(HttpServletRequest request, SessionUser user) {
        SellerDashboardStatsDTO stats = new SellerDashboardStatsDTO();
        stats.setTotalProducts(salesService.productCount(user.getId()));
        stats.setActiveProducts(salesService.activeProductCount(user.getId()));
        stats.setTotalOrders(salesService.orderCount(user.getId()));
        stats.setPendingOrders(salesService.orderCountByStatus(user.getId(), OrderStatus.PENDING));
        stats.setConfirmedOrders(salesService.orderCountByStatus(user.getId(), OrderStatus.CONFIRMED));
        stats.setShippedOrders(salesService.orderCountByStatus(user.getId(), OrderStatus.SHIPPED));
        stats.setDeliveredOrders(salesService.orderCountByStatus(user.getId(), OrderStatus.DELIVERED));
        stats.setRevenue(salesService.revenue(user.getId()));
        stats.setLowStockProducts(salesService.lowStockProducts(user.getId(), LOW_STOCK_THRESHOLD));
        stats.getLowStockProducts().forEach(p -> p.setSellerName(null));
        request.setAttribute("stats", stats);
    }

    private void products(HttpServletRequest request, SessionUser user) {
        List<ProductResponseDTO> products = assembler.assembleAll(productService.listBySeller(user.getId()));
        request.setAttribute("products", products);
    }

    private void newProduct(HttpServletRequest request, SessionUser user) {
        request.setAttribute("product", new Product());
        request.setAttribute("categories", Category.ALL);
    }

    private void editProduct(HttpServletRequest request, SessionUser user) {
        try {
            Product product = productService.getOwned(user.getId(), idOf(request));
            request.setAttribute("product", product);
            request.setAttribute("categories", Category.ALL);
        } catch (AppException e) {
            error(request, e.getMessage());
            products(request, user);
            request.setAttribute("forwardToProducts", true);
        }
    }

    private void orders(HttpServletRequest request, SessionUser user) {
        List<OrderResponseDTO> orders = orderService.sellerOrders(user.getId()).stream()
                .map(order -> OrderResponseAssembler.withItems(order, orderService.itemsFor(order.getId())))
                .collect(Collectors.toList());
        request.setAttribute("orders", orders);
        request.setAttribute("allowedTransitions", Arrays.asList(OrderStatus.values()));
    }

    private void sales(HttpServletRequest request, SessionUser user) {
        request.setAttribute("totalProducts", salesService.productCount(user.getId()));
        request.setAttribute("unitsSold", salesService.unitsSold(user.getId()));
        request.setAttribute("revenue", salesService.revenue(user.getId()));
        request.setAttribute("topProducts", salesService.topProducts(user.getId(), 10));
    }

    private String actionOf(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        String prefix = "/seller/";
        if (path.equals("/seller") || path.equals(prefix)) {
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