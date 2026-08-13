package com.janathulfrathose.janathulfrathosemart.servlet;

import com.janathulfrathose.janathulfrathosemart.dto.ReviewResponseDTO;
import com.janathulfrathose.janathulfrathosemart.exception.AppException;
import com.janathulfrathose.janathulfrathosemart.model.Review;
import com.janathulfrathose.janathulfrathosemart.service.ReviewService;
import com.janathulfrathose.janathulfrathosemart.service.ServiceFactory;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/** Review API: list a product's reviews and submit your own. */
@WebServlet("/api/v1/reviews")
public class ApiReviewServlet extends BaseServlet {

    private final ReviewService reviewService = ServiceFactory.instance().reviewService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long productId = Long.parseLong(request.getParameter("productId"));
            List<ReviewResponseDTO> reviews = reviewService.forProduct(productId).stream()
                    .map(ReviewResponseDTO::from)
                    .collect(Collectors.toList());
            jsonOk(response, reviews);
        } catch (NumberFormatException e) {
            jsonBadRequest(response, "VALIDATION_ERROR", "Missing or invalid productId.");
        } catch (AppException e) {
            jsonError(response, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long userId = requireUserId(request);
            long productId = Long.parseLong(request.getParameter("productId"));
            Review review = reviewService.create(userId, productId,
                    request.getParameter("rating"), request.getParameter("comment"));
            jsonCreated(response, ReviewResponseDTO.from(review));
        } catch (NumberFormatException e) {
            jsonBadRequest(response, "VALIDATION_ERROR", "Missing or invalid productId.");
        } catch (AppException e) {
            jsonError(response, e);
        } catch (Unauthenticated e) {
            jsonBadRequest(response, "UNAUTHENTICATED", "Login required.");
        }
    }
}