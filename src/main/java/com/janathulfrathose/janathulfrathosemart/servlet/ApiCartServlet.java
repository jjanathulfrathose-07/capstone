package com.janathulfrathose.janathulfrathosemart.servlet;

import com.janathulfrathose.janathulfrathosemart.dto.ApiResponse;
import com.janathulfrathose.janathulfrathosemart.dto.CartResponseDTO;
import com.janathulfrathose.janathulfrathosemart.dto.SessionUser;
import com.janathulfrathose.janathulfrathosemart.exception.AppException;
import com.janathulfrathose.janathulfrathosemart.model.CartItem;
import com.janathulfrathose.janathulfrathosemart.service.CartService;
import com.janathulfrathose.janathulfrathosemart.service.ServiceFactory;
import com.janathulfrathose.janathulfrathosemart.util.InputValidator;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** Buyer cart API. Always scoped to the authenticated session user. */
@WebServlet("/api/v1/cart")
public class ApiCartServlet extends BaseServlet {

    private final CartService cartService = ServiceFactory.instance().cartService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long userId = requireUserId(request);
            List<CartItem> items = cartService.getCart(userId);
            jsonOk(response, CartResponseDTO.of(items));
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
            String action = request.getParameter("action");
            if (action == null) {
                jsonBadRequest(response, "VALIDATION_ERROR", "Missing action.");
                return;
            }
            switch (action) {
                case "add":
                    cartService.add(userId, longParam(request, "productId"),
                            InputValidator.requireQuantity(request.getParameter("quantity")));
                    jsonCreated(response, ApiResponse.success(mapOf("count", cartService.count(userId))));
                    break;
                case "update":
                    cartService.updateQuantity(userId, longParam(request, "cartItemId"),
                            InputValidator.requireQuantity(request.getParameter("quantity")));
                    jsonOk(response, ApiResponse.success(mapOf("count", cartService.count(userId))));
                    break;
                case "remove":
                    cartService.remove(userId, longParam(request, "cartItemId"));
                    jsonOk(response, ApiResponse.success(mapOf("count", cartService.count(userId))));
                    break;
                case "clear":
                    cartService.clear(userId);
                    jsonOk(response, ApiResponse.success(mapOf("count", 0)));
                    break;
                default:
                    jsonBadRequest(response, "VALIDATION_ERROR", "Unknown cart action.");
            }
        } catch (AppException e) {
            jsonError(response, e);
        } catch (Unauthenticated e) {
            jsonBadRequest(response, "UNAUTHENTICATED", "Login required.");
        }
    }

    private long longParam(HttpServletRequest request, String name) {
        try {
            return Long.parseLong(request.getParameter(name));
        } catch (NumberFormatException e) {
            throw new com.janathulfrathose.janathulfrathosemart.exception.ValidationException("Invalid parameter: " + name);
        }
    }
}