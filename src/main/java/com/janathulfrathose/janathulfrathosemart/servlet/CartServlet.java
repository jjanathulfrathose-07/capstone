package com.janathulfrathose.janathulfrathosemart.servlet;

import com.janathulfrathose.janathulfrathosemart.dto.CartResponseDTO;
import com.janathulfrathose.janathulfrathosemart.dto.SessionUser;
import com.janathulfrathose.janathulfrathosemart.service.CartService;
import com.janathulfrathose.janathulfrathosemart.service.ServiceFactory;
import com.janathulfrathose.janathulfrathosemart.util.InputValidator;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Shopping cart: view (GET), add/update/remove (POST). */
@WebServlet("/cart")
public class CartServlet extends BaseServlet {

    private final CartService cartService = ServiceFactory.instance().cartService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        SessionUser user = currentUser(request);
        if (user == null) {
            redirect("/login", request, response);
            return;
        }
        request.setAttribute("cart", CartResponseDTO.of(cartService.getCart(user.getId())));
        request.setAttribute("cartCount", cartService.count(user.getId()));
        forward(VIEW + "/shop/cart.jsp", request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        SessionUser user = currentUser(request);
        if (user == null) {
            redirect("/login", request, response);
            return;
        }
        String action = request.getParameter("action");
        try {
            switch (action == null ? "" : action) {
                case "add": {
                    long productId = Long.parseLong(request.getParameter("productId"));
                    int quantity = InputValidator.requireQuantity(request.getParameter("quantity"));
                    cartService.add(user.getId(), productId, quantity);
                    success(request, "Added to cart.");
                    redirect("/product?id=" + productId, request, response);
                    return;
                }
                case "update": {
                    long itemId = Long.parseLong(request.getParameter("itemId"));
                    int quantity = InputValidator.requireQuantity(request.getParameter("quantity"));
                    cartService.updateQuantity(user.getId(), itemId, quantity);
                    success(request, "Cart updated.");
                    break;
                }
                case "remove": {
                    long itemId = Long.parseLong(request.getParameter("itemId"));
                    cartService.remove(user.getId(), itemId);
                    success(request, "Item removed from cart.");
                    break;
                }
                default:
                    error(request, "Unknown cart action.");
            }
        } catch (RuntimeException e) {
            error(request, e.getMessage());
        }
        redirect("/cart", request, response);
    }
}