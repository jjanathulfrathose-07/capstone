package com.janathulfrathose.janathulfrathosemart.exception;

/** A resource that should exist (product, user, order) was not found. */
public class NotFoundException extends AppException {

    public NotFoundException(String message) {
        super("NOT_FOUND", message);
    }

    @Override
    public int httpStatus() {
        return 404;
    }
}