package com.janathulfrathose.janathulfrathosemart.servlet;

import com.janathulfrathose.janathulfrathosemart.dto.ProductResponseDTO;
import com.janathulfrathose.janathulfrathosemart.model.Product;
import com.janathulfrathose.janathulfrathosemart.service.ReviewService;

import java.util.ArrayList;
import java.util.List;

/** Maps products to their view DTOs and enriches them with review aggregates. */
public final class ProductAssembler {

    private final ReviewService reviewService;

    public ProductAssembler(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    public ProductResponseDTO assemble(Product product) {
        ProductResponseDTO dto = ProductResponseDTO.from(product);
        dto.setAverageRating(reviewService.averageRating(product.getId()));
        dto.setReviewCount((int) reviewService.reviewCount(product.getId()));
        return dto;
    }

    public List<ProductResponseDTO> assembleAll(List<Product> products) {
        List<ProductResponseDTO> result = new ArrayList<>();
        for (Product product : products) {
            result.add(assemble(product));
        }
        return result;
    }
}