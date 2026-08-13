package com.janathulfrathose.janathulfrathosemart.service;

import com.janathulfrathose.janathulfrathosemart.dao.ProductDAO;
import com.janathulfrathose.janathulfrathosemart.dao.WishlistDAO;
import com.janathulfrathose.janathulfrathosemart.exception.NotFoundException;
import com.janathulfrathose.janathulfrathosemart.model.Product;
import com.janathulfrathose.janathulfrathosemart.model.WishlistItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WishlistServiceTest {

    @Mock
    private WishlistDAO wishlistDAO;

    @Mock
    private ProductDAO productDAO;

    private WishlistService wishlistService;

    @BeforeEach
    void setUp() {
        wishlistService = new WishlistService(wishlistDAO, productDAO);
    }

    @Test
    void addThrowsWhenProductMissing() {
        when(productDAO.findById(9L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> wishlistService.add(1L, 9L));
        verify(wishlistDAO, never()).add(anyLong(), anyLong());
    }

    @Test
    void addOnlyInsertsWhenAbsent() {
        Product p = new Product();
        p.setId(3L);
        when(productDAO.findById(3L)).thenReturn(Optional.of(p));
        when(wishlistDAO.exists(1L, 3L)).thenReturn(false);

        wishlistService.add(1L, 3L);

        verify(wishlistDAO).add(1L, 3L);
    }

    @Test
    void addSkipsWhenAlreadyWished() {
        Product p = new Product();
        p.setId(3L);
        when(productDAO.findById(3L)).thenReturn(Optional.of(p));
        when(wishlistDAO.exists(1L, 3L)).thenReturn(true);

        wishlistService.add(1L, 3L);

        verify(wishlistDAO, never()).add(anyLong(), anyLong());
    }

    @Test
    void listDelegates() {
        when(wishlistDAO.findByUserId(1L)).thenReturn(
                List.of(new WishlistItem(1L, 3L)));
        List<WishlistItem> items = wishlistService.list(1L);
        assertEquals(1, items.size());
    }

    @Test
    void countDelegates() {
        when(wishlistDAO.countByUser(1L)).thenReturn(2L);
        assertEquals(2, wishlistService.count(1L));
    }
}