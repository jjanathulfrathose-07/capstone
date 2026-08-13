package com.janathulfrathose.janathulfrathosemart.model;

/** The three roles supported by the marketplace. */
public enum UserRole {
    BUYER,
    SELLER,
    ADMIN;

    public static UserRole fromString(String value) {
        for (UserRole role : values()) {
            if (role.name().equalsIgnoreCase(value)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown role: " + value);
    }
}