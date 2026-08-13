package com.janathulfrathose.janathulfrathosemart.exception;

/** Something went wrong while talking to the database. */
public class DatabaseException extends AppException {

    public DatabaseException(String message, Throwable cause) {
        super("DATABASE_ERROR", message, cause);
    }

    @Override
    public int httpStatus() {
        return 500;
    }
}