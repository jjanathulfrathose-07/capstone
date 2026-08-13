package com.janathulfrathose.janathulfrathosemart.exception;

/** The current user may not perform the requested action. */
public class AuthorizationException extends AppException {

    public AuthorizationException(String message) {
        super("FORBIDDEN", message);
    }

    @Override
    public int httpStatus() {
        return 403;
    }
}