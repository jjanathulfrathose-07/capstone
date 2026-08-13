package com.janathulfrathose.janathulfrathosemart.exception;

/** Login failed or no valid session exists. */
public class AuthenticationException extends AppException {

    public AuthenticationException(String message) {
        super("UNAUTHENTICATED", message);
    }

    @Override
    public int httpStatus() {
        return 401;
    }
}