package com.janathulfrathose.janathulfrathosemart.util;

import com.janathulfrathose.janathulfrathosemart.exception.ValidationException;

import java.math.BigDecimal;
import java.net.URI;
import java.net.URISyntaxException;

/**
 * Server-side input validation. The UI validates too, but the server is the
 * real gatekeeper: nothing reaches the service layer without a check here.
 */
public final class InputValidator {

    private static final String EMAIL_REGEX = "^[\\w.+-]+@[\\w-]+\\.[\\w.-]+$";

    private InputValidator() {
    }

    public static String requireName(String value) {
        if (value == null || value.trim().length() < 2) {
            throw new ValidationException("Name must be at least 2 characters long.");
        }
        return value.trim();
    }

    public static String requireEmail(String value) {
        if (value == null || !value.trim().matches(EMAIL_REGEX)) {
            throw new ValidationException("Please enter a valid email address.");
        }
        return value.trim().toLowerCase();
    }

    public static String requirePassword(String value) {
        if (value == null || value.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters long.");
        }
        return value;
    }

    public static String requireProductName(String value) {
        if (value == null || value.trim().length() < 2 || value.trim().length() > 150) {
            throw new ValidationException("Product name must be between 2 and 150 characters.");
        }
        return value.trim();
    }

    public static String requireDescription(String value) {
        if (value == null || value.trim().length() < 5 || value.trim().length() > 3000) {
            throw new ValidationException("Description must be between 5 and 3000 characters.");
        }
        return value.trim();
    }

    public static BigDecimal requirePositivePrice(String value) {
        BigDecimal price = parsePrice(value);
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Price must be greater than zero.");
        }
        return price;
    }

    public static BigDecimal parsePrice(String value) {
        if (value == null || value.isBlank()) {
            throw new ValidationException("Price is required.");
        }
        try {
            return new BigDecimal(value.trim()).setScale(2, java.math.RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new ValidationException("Price must be a valid number.");
        }
    }

    public static int requireStock(String value) {
        if (value == null || value.isBlank()) {
            throw new ValidationException("Stock quantity is required.");
        }
        try {
            int stock = Integer.parseInt(value.trim());
            if (stock < 0) {
                throw new ValidationException("Stock quantity cannot be negative.");
            }
            return stock;
        } catch (NumberFormatException e) {
            throw new ValidationException("Stock quantity must be a whole number.");
        }
    }

    public static String requireCategory(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException("Category is required.");
        }
        return value.trim();
    }

    public static String optionalImageUrl(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String url = value.trim();
        try {
            URI uri = new URI(url);
            if (uri.getScheme() == null || uri.getHost() == null) {
                throw new ValidationException("Image URL must be a valid absolute URL.");
            }
        } catch (URISyntaxException e) {
            throw new ValidationException("Image URL must be a valid absolute URL.");
        }
        return url;
    }

    public static int requireQuantity(String value) {
        if (value == null || value.isBlank()) {
            throw new ValidationException("Quantity is required.");
        }
        try {
            int qty = Integer.parseInt(value.trim());
            if (qty < 1) {
                throw new ValidationException("Quantity must be at least 1.");
            }
            return qty;
        } catch (NumberFormatException e) {
            throw new ValidationException("Quantity must be a whole number.");
        }
    }

    public static int requireRating(String value) {
        try {
            int rating = Integer.parseInt(value);
            if (rating < 1 || rating > 5) {
                throw new ValidationException("Rating must be between 1 and 5 stars.");
            }
            return rating;
        } catch (NumberFormatException e) {
            throw new ValidationException("Rating must be between 1 and 5 stars.");
        }
    }

    public static String optionalComment(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > 1000) {
            throw new ValidationException("Review comment must be under 1000 characters.");
        }
        return trimmed;
    }
}