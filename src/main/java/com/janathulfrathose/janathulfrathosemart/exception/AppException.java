package com.janathulfrathose.janathulfrathosemart.exception;

/**
 * Base for all application exceptions. Carries a stable error code used in
 * the API envelope and a user-friendly message that is safe to show.
 */
public abstract class AppException extends RuntimeException {

    private final String errorCode;

    protected AppException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    protected AppException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }

    /** The HTTP status the API should return for this error. */
    public abstract int httpStatus();
}