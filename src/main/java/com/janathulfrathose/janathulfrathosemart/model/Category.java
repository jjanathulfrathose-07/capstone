package com.janathulfrathose.janathulfrathosemart.model;

import java.util.Arrays;
import java.util.List;

/** The marketplace's product categories (as advertised by sellers). */
public final class Category {

    public static final List<String> ALL = Arrays.asList(
            "Electronics",
            "Fashion",
            "Home & Kitchen",
            "Sports & Outdoors",
            "Books & Stationery",
            "Toys & Games",
            "Beauty",
            "Grocery",
            "Other");

    private Category() {
    }
}