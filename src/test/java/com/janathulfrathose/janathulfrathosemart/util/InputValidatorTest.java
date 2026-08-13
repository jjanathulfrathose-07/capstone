package com.janathulfrathose.janathulfrathosemart.util;

import com.janathulfrathose.janathulfrathosemart.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InputValidatorTest {

    @Test
    void requireNameTrimsAndValidatesLength() {
        assertEquals("Alice", InputValidator.requireName("  Alice  "));
        assertThrows(ValidationException.class, () -> InputValidator.requireName("A"));
        assertThrows(ValidationException.class, () -> InputValidator.requireName(null));
    }

    @Test
    void requireEmailNormalisesToLowerCase() {
        assertEquals("buyer@example.com", InputValidator.requireEmail("  Buyer@Example.COM "));
        assertThrows(ValidationException.class, () -> InputValidator.requireEmail("not-an-email"));
    }

    @Test
    void requirePasswordRejectsShortPasswords() {
        assertThrows(ValidationException.class, () -> InputValidator.requirePassword("12345"));
        assertEquals("secret123", InputValidator.requirePassword("secret123"));
    }

    @Test
    void requirePositivePriceRejectsZeroAndNegative() {
        assertThrows(ValidationException.class, () -> InputValidator.requirePositivePrice("0"));
        assertThrows(ValidationException.class, () -> InputValidator.requirePositivePrice("-1.5"));
        assertThrows(ValidationException.class, () -> InputValidator.requirePositivePrice("abc"));
        assertEquals(new BigDecimal("9.99"), InputValidator.requirePositivePrice("9.99"));
    }

    @Test
    void parsePriceRoundsToTwoDecimals() {
        assertEquals(new BigDecimal("10.01"), InputValidator.parsePrice("10.005"));
        assertEquals(new BigDecimal("3.14"), InputValidator.parsePrice("3.14"));
    }

    @Test
    void requireStockAcceptsZeroButNotNegative() {
        assertEquals(0, InputValidator.requireStock("0"));
        assertEquals(25, InputValidator.requireStock("25"));
        assertThrows(ValidationException.class, () -> InputValidator.requireStock("-1"));
        assertThrows(ValidationException.class, () -> InputValidator.requireStock("many"));
        assertThrows(ValidationException.class, () -> InputValidator.requireStock(null));
    }

    @Test
    void optionalImageUrlReturnsNullWhenBlank() {
        assertNull(InputValidator.optionalImageUrl(""));
        assertNull(InputValidator.optionalImageUrl("   "));
        assertNull(InputValidator.optionalImageUrl(null));
    }

    @Test
    void optionalImageUrlRejectsRelativeUrls() {
        assertThrows(ValidationException.class, () -> InputValidator.optionalImageUrl("/images/pic.png"));
        assertThrows(ValidationException.class, () -> InputValidator.optionalImageUrl("pic.png"));
    }

    @Test
    void requireQuantityMustBePositive() {
        assertEquals(3, InputValidator.requireQuantity("3"));
        assertThrows(ValidationException.class, () -> InputValidator.requireQuantity("0"));
        assertThrows(ValidationException.class, () -> InputValidator.requireQuantity("-2"));
        assertThrows(ValidationException.class, () -> InputValidator.requireQuantity("x"));
    }

    @Test
    void requireRatingBounds() {
        assertEquals(1, InputValidator.requireRating("1"));
        assertEquals(5, InputValidator.requireRating("5"));
        assertThrows(ValidationException.class, () -> InputValidator.requireRating("0"));
        assertThrows(ValidationException.class, () -> InputValidator.requireRating("6"));
        assertThrows(ValidationException.class, () -> InputValidator.requireRating("stars"));
    }

    @Test
    void optionalCommentStripsAndLimitsLength() {
        assertNull(InputValidator.optionalComment("  "));
        assertEquals("Great", InputValidator.optionalComment("  Great  "));
        String tooLong = "a".repeat(1001);
        assertThrows(ValidationException.class, () -> InputValidator.optionalComment(tooLong));
    }
}
