package com.janathulfrathose.janathulfrathosemart.servlet;

import com.janathulfrathose.janathulfrathosemart.dto.OrderResponseDTO;
import com.janathulfrathose.janathulfrathosemart.dto.SessionUser;
import com.janathulfrathose.janathulfrathosemart.model.Order;
import com.janathulfrathose.janathulfrathosemart.service.OrderService;
import com.janathulfrathose.janathulfrathosemart.service.ServiceFactory;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/** Buyer order history and order details. */
@WebServlet("/orders")
public class OrderServlet extends BaseServlet {

    private final OrderService orderService = ServiceFactory.instance().orderService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        SessionUser user = currentUser(request);
        if (user == null) {
            redirect("/login", request, response);
            return;
        }
        List<OrderResponseDTO> orders = orderService.buyerOrders(user.getId()).stream()
                .map(OrderResponseAssembler::empty)
                .collect(Collectors.toList());
        request.setAttribute("orders", orders);
        forward(VIEW + "/buyer/orders.jsp", request, response);
    }
}