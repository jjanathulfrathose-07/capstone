package com.janathulfrathose.janathulfrathosemart.service;

import com.janathulfrathose.janathulfrathosemart.dao.ProductDAO;
import com.janathulfrathose.janathulfrathosemart.exception.AuthorizationException;
import com.janathulfrathose.janathulfrathosemart.exception.NotFoundException;
import com.janathulfrathose.janathulfrathosemart.model.Product;
import com.janathulfrathose.janathulfrathosemart.util.InputValidator;

import java.math.BigDecimal;
import java.util.List;

/** Product browsing and seller product management. */
public class ProductService {

    private final ProductDAO productDAO;

    public ProductService(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }

    public List<Product> browse(String keyword, String category, int page, int pageSize) {
        return productDAO.search(keyword, category, page, pageSize);
    }

    public long countFor(String keyword, String category) {
        return productDAO.countSearch(keyword, category);
    }

    public Product findById(long id) {
        return productDAO.findById(id)
                .orElseThrow(() -> new NotFoundException("This product is no longer available."));
    }

    public List<Product> findBySeller(long sellerId) {
        return productDAO.findBySellerId(sellerId);
    }

    public List<Product> listBySeller(long sellerId) {
        return findBySeller(sellerId);
    }

    public Product getOwned(long sellerId, long productId) {
        Product product = findById(productId);
        if (product.getSellerId() != sellerId) {
            throw new AuthorizationException("You do not have permission to access this product.");
        }
        return product;
    }

    /** Creates a product; the seller identity comes from the authenticated session. */
    public Product create(long sellerId, String name, String description, String price,
                          String stock, String category, String imageUrl) {
        Product product = new Product(
                sellerId,
                InputValidator.requireProductName(name),
                InputValidator.requireDescription(description),
                InputValidator.requirePositivePrice(price),
                InputValidator.requireStock(stock),
                InputValidator.requireCategory(category),
                InputValidator.optionalImageUrl(imageUrl));
        return productDAO.insert(product);
    }

    /** Edits a product, guarding ownership so a seller can't touch another's listing. */
    public Product update(long sellerId, long productId, String name, String description, String price,
                          String stock, String category, String imageUrl) {
        Product existing = findById(productId);
        if (existing.getSellerId() != sellerId) {
            throw new AuthorizationException("You do not have permission to modify this product.");
        }
        existing.setName(InputValidator.requireProductName(name));
        existing.setDescription(InputValidator.requireDescription(description));
        existing.setPrice(InputValidator.requirePositivePrice(price));
        existing.setStockQty(InputValidator.requireStock(stock));
        existing.setCategory(InputValidator.requireCategory(category));
        existing.setImageUrl(InputValidator.optionalImageUrl(imageUrl));
        productDAO.update(existing);
        return existing;
    }

    /** Deletes only if the seller owns the product. */
    public void delete(long sellerId, long productId) {
        int deleted = productDAO.delete(productId, sellerId);
        if (deleted == 0) {
            throw new NotFoundException("Product not found or you do not own it.");
        }
    }

    /** Admin moderation: removes a listing regardless of owner. */
    public void deleteAny(long productId) {
        if (!productDAO.deleteById(productId)) {
            throw new NotFoundException("Product not found.");
        }
    }

    public BigDecimal priceOf(long productId) {
        return findById(productId).getPrice();
    }
}