package com.janathulfrathose.janathulfrathosemart.servlet;

import com.janathulfrathose.janathulfrathosemart.dto.ProductResponseDTO;
import com.janathulfrathose.janathulfrathosemart.exception.AppException;
import com.janathulfrathose.janathulfrathosemart.model.WishlistItem;
import com.janathulfrathose.janathulfrathosemart.service.ServiceFactory;
import com.janathulfrathose.janathulfrathosemart.service.WishlistService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/** Buyer wishlist API. */
@WebServlet("/api/v1/wishlist")
public class ApiWishlistServlet extends BaseServlet {

    private final WishlistService wishlistService = ServiceFactory.instance().wishlistService();
    private final ProductAssembler assembler = new ProductAssembler(ServiceFactory.instance().reviewService());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long userId = requireUserId(request);
            List<ProductResponseDTO> products = wishlistService.list(userId).stream()
                    .map(WishlistItem::getProduct)
                    .map(assembler::assemble)
                    .collect(Collectors.toList());
            jsonOk(response, products);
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
            long productId = Long.parseLong(request.getParameter("productId"));
            if ("remove".equals(request.getParameter("action"))) {
                wishlistService.remove(userId, productId);
            } else {
                wishlistService.add(userId, productId);
            }
            jsonOk(response, mapOf("count", wishlistService.count(userId)));
        } catch (NumberFormatException e) {
            jsonBadRequest(response, "VALIDATION_ERROR", "Missing or invalid productId.");
        } catch (AppException e) {
            jsonError(response, e);
        } catch (Unauthenticated e) {
            jsonBadRequest(response, "UNAUTHENTICATED", "Login required.");
        }
    }
}