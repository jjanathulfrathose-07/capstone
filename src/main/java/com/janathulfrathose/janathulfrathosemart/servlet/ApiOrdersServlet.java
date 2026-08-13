package com.janathulfrathose.janathulfrathosemart.servlet;

import com.janathulfrathose.janathulfrathosemart.dto.ApiResponse;
import com.janathulfrathose.janathulfrathosemart.dto.OrderResponseDTO;
import com.janathulfrathose.janathulfrathosemart.dto.SessionUser;
import com.janathulfrathose.janathulfrathosemart.exception.AppException;
import com.janathulfrathose.janathulfrathosemart.service.OrderService;
import com.janathulfrathose.janathulfrathosemart.service.ServiceFactory;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/** Buyer order API: list your orders and place new ones. */
@WebServlet("/api/v1/orders")
public class ApiOrdersServlet extends BaseServlet {

    private final OrderService orderService = ServiceFactory.instance().orderService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long userId = requireUserId(request);
            List<OrderResponseDTO> orders = orderService.buyerOrders(userId).stream()
                    .map(order -> OrderResponseAssembler.withItems(order, orderService.itemsFor(order.getId())))
                    .collect(Collectors.toList());
            jsonOk(response, orders);
        } catch (AppException e) {
            jsonError(response, e);
        } catch (Unauthenticated e) {
            jsonBadRequest(response, "UNAUTHENTICATED", "Login required.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long userId = requireUserId(request);
            boolean confirmed = Boolean.parseBoolean(request.getParameter("confirmed"));
            var order = orderService.checkout(userId, confirmed);
            jsonCreated(response, OrderResponseAssembler.withItems(order, orderService.itemsFor(order.getId())));
        } catch (AppException e) {
            jsonError(response, e);
        } catch (Unauthenticated e) {
            jsonBadRequest(response, "UNAUTHENTICATED", "Login required.");
        }
    }
}