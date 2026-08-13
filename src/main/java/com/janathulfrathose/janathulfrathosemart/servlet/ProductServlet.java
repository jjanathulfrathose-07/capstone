package com.janathulfrathose.janathulfrathosemart.servlet;

import com.janathulfrathose.janathulfrathosemart.dto.ProductResponseDTO;
import com.janathulfrathose.janathulfrathosemart.dto.ReviewResponseDTO;
import com.janathulfrathose.janathulfrathosemart.dto.SessionUser;
import com.janathulfrathose.janathulfrathosemart.exception.AppException;
import com.janathulfrathose.janathulfrathosemart.model.OrderItem;
import com.janathulfrathose.janathulfrathosemart.service.OrderService;
import com.janathulfrathose.janathulfrathosemart.service.ProductService;
import com.janathulfrathose.janathulfrathosemart.service.ReviewService;
import com.janathulfrathose.janathulfrathosemart.service.ServiceFactory;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/** Product detail page with reviews. Review submission is a POST. */
@WebServlet("/product")
public class ProductServlet extends BaseServlet {

    private final ProductService productService = ServiceFactory.instance().productService();
    private final ReviewService reviewService = ServiceFactory.instance().reviewService();
    private final ProductAssembler assembler = new ProductAssembler(reviewService);

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        long productId = parseId(request);
        if (productId <= 0) {
            notFound(response);
            return;
        }
        try {
            ProductResponseDTO product = assembler.assemble(productService.findById(productId));
            List<ReviewResponseDTO> reviews = reviewService.forProduct(productId).stream()
                    .map(ReviewResponseDTO::from)
                    .collect(Collectors.toList());

            request.setAttribute("product", product);
            request.setAttribute("reviews", reviews);
            request.setAttribute("hasReviewed", hasReviewed(request, productId));
            request.setAttribute("canReview", canBuyOrReview(request, productId));
            forward(VIEW + "/shop/product.jsp", request, response);
        } catch (AppException e) {
            notFound(response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        long productId = parseId(request);
        try {
            long userId = requireUserId(request);
            reviewService.create(userId, productId,
                    request.getParameter("rating"),
                    request.getParameter("comment"));
            success(request, "Thank you! Your review has been posted.");
        } catch (RuntimeException e) {
            error(request, e.getMessage());
        }
        redirect("/product?id=" + productId, request, response);
    }

    private boolean hasReviewed(HttpServletRequest request, long productId) {
        SessionUser user = currentUser(request);
        return user != null && reviewService.forProduct(productId).stream()
                .anyMatch(r -> r.getUserId().equals(user.getId()));
    }

    /** True once the user has an active order containing this product (may review). */
    private boolean canBuyOrReview(HttpServletRequest request, long productId) {
        SessionUser user = currentUser(request);
        if (user == null) {
            return false;
        }
        OrderService orderService = ServiceFactory.instance().orderService();
        for (com.janathulfrathose.janathulfrathosemart.model.Order order : orderService.buyerOrders(user.getId())) {
            List<OrderItem> items = orderService.itemsFor(order.getId());
            if (items.stream().anyMatch(i -> i.getProductId() == productId)) {
                return true;
            }
        }
        return false;
    }

    private long parseId(HttpServletRequest request) {
        try {
            return Long.parseLong(request.getParameter("id"));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void notFound(HttpServletResponse response) throws IOException {
        response.sendError(HttpServletResponse.SC_NOT_FOUND);
    }
}