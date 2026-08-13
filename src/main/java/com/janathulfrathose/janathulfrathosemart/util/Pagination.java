package com.janathulfrathose.janathulfrathosemart.util;

/** Paging helpers shared by listings and admin/seller tables. */
public final class Pagination {

    public static final int DEFAULT_PAGE_SIZE = 12;

    private Pagination() {
    }

    public static int page(String rawPage) {
        try {
            return Math.max(1, Integer.parseInt(rawPage));
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    public static int pageSize(String rawPageSize) {
        try {
            int size = Integer.parseInt(rawPageSize);
            return Math.min(48, Math.max(1, size));
        } catch (NumberFormatException e) {
            return DEFAULT_PAGE_SIZE;
        }
    }

    public static int offset(int page, int pageSize) {
        return (page - 1) * pageSize;
    }

    public static int totalPages(long total, int pageSize) {
        return (int) Math.max(1, (total + pageSize - 1) / pageSize);
    }
}