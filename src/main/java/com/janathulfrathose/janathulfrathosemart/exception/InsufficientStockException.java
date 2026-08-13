package com.janathulfrathose.janathulfrathosemart.exception;

/** The requested quantity exceeds what is currently in stock. */
public class InsufficientStockException extends AppException {

    public InsufficientStockException(String message) {
        super("INSUFFICIENT_STOCK", message);
    }

    @Override
    public int httpStatus() {
        return 409;
    }
}