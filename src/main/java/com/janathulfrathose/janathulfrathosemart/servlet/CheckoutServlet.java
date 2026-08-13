package com.janathulfrathose.janathulfrathosemart.servlet;

import com.janathulfrathose.janathulfrathosemart.dto.CartResponseDTO;
import com.janathulfrathose.janathulfrathosemart.dto.SessionUser;
import com.janathulfrathose.janathulfrathosemart.model.Order;
import com.janathulfrathose.janathulfrathosemart.service.OrderService;
import com.janathulfrathose.janathulfrathosemart.service.ServiceFactory;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Two-step mock checkout:
 * 1. GET  - show a summary (review your order);
 * 2. POST - pretend the bank approved the payment, then place the order
 *           inside a transaction.
 */
@WebServlet("/checkout")
public class CheckoutServlet extends BaseServlet {

    private final OrderService orderService = ServiceFactory.instance().orderService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        SessionUser user = currentUser(request);
        if (user == null) {
            redirect("/login", request, response);
            return;
        }
        request.setAttribute("cart", CartResponseDTO.of(
                ServiceFactory.instance().cartService().getCart(user.getId())));
        forward(VIEW + "/shop/checkout.jsp", request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        SessionUser user = currentUser(request);
        if (user == null) {
            redirect("/login", request, response);
            return;
        }
        try {
            // "mockPaymentConfirmed" simulates the payment gateway succeeding.
            Order order = orderService.checkout(user.getId(), true);
            request.setAttribute("order", OrderResponseAssembler.withItems(
                    order, orderService.itemsFor(order.getId())));
            forward(VIEW + "/shop/order-success.jsp", request, response);
        } catch (RuntimeException e) {
            error(request, e.getMessage());
            redirect("/cart", request, response);
        }
    }
}