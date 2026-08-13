package com.janathulfrathose.janathulfrathosemart.exception;

/** Required fields are missing, malformed or out of range. */
public class ValidationException extends AppException {

    public ValidationException(String message) {
        super("VALIDATION_ERROR", message);
    }

    @Override
    public int httpStatus() {
        return 400;
    }
}