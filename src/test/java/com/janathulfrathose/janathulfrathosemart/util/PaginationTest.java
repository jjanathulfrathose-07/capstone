package com.janathulfrathose.janathulfrathosemart.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaginationTest {

    @Test
    void pageParsesPositiveNumbers() {
        assertEquals(1, Pagination.page("1"));
        assertEquals(7, Pagination.page("7"));
    }

    @Test
    void pageClampsToAtLeastOne() {
        assertEquals(1, Pagination.page("0"));
        assertEquals(1, Pagination.page("-3"));
        assertEquals(1, Pagination.page("abc"));
        assertEquals(1, Pagination.page(null));
    }

    @Test
    void pageSizeUsesDefaultWhenInvalid() {
        assertEquals(Pagination.DEFAULT_PAGE_SIZE, Pagination.pageSize(null));
        assertEquals(Pagination.DEFAULT_PAGE_SIZE, Pagination.pageSize("not-a-number"));
    }

    @Test
    void pageSizeClampsRange() {
        assertEquals(1, Pagination.pageSize("0"));
        assertEquals(1, Pagination.pageSize("-5"));
        assertEquals(48, Pagination.pageSize("100"));
        assertEquals(20, Pagination.pageSize("20"));
    }

    @Test
    void offsetIsZeroBased() {
        assertEquals(0, Pagination.offset(1, 12));
        assertEquals(12, Pagination.offset(2, 12));
        assertEquals(48, Pagination.offset(3, 24));
    }

    @Test
    void totalPagesRoundsUp() {
        assertEquals(1, Pagination.totalPages(0, 12));
        assertEquals(1, Pagination.totalPages(1, 12));
        assertEquals(1, Pagination.totalPages(12, 12));
        assertEquals(2, Pagination.totalPages(13, 12));
        assertEquals(5, Pagination.totalPages(100, 20));
    }
}
