package com.janathulfrathose.janathulfrathosemart.service;

import com.janathulfrathose.janathulfrathosemart.dao.CartDAO;
import com.janathulfrathose.janathulfrathosemart.dao.ProductDAO;
import com.janathulfrathose.janathulfrathosemart.exception.InsufficientStockException;
import com.janathulfrathose.janathulfrathosemart.exception.NotFoundException;
import com.janathulfrathose.janathulfrathosemart.model.CartItem;
import com.janathulfrathose.janathulfrathosemart.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartDAO cartDAO;

    @Mock
    private ProductDAO productDAO;

    private CartService cartService;

    @BeforeEach
    void setUp() {
        cartService = new CartService(cartDAO, productDAO);
    }

    private Product product(long id, int stock) {
        Product p = new Product();
        p.setId(id);
        p.setName("Widget");
        p.setPrice(new BigDecimal("5.00"));
        p.setStockQty(stock);
        return p;
    }

    @Test
    void addThrowsWhenProductMissing() {
        when(productDAO.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> cartService.add(1L, 99L, 1));
    }

    @Test
    void addThrowsWhenStockExceededForNewItem() {
        when(productDAO.findById(1L)).thenReturn(Optional.of(product(1L, 3)));
        when(cartDAO.find(1L, 1L)).thenReturn(null);
        assertThrows(InsufficientStockException.class, () -> cartService.add(1L, 1L, 4));
        verify(cartDAO, never()).addItem(any());
    }

    @Test
    void addThrowsWhenCombinedQuantityExceedsStock() {
        Product p = product(1L, 5);
        when(productDAO.findById(1L)).thenReturn(Optional.of(p));
        CartItem existing = new CartItem(1L, 1L, 4);
        existing.setProduct(p);
        when(cartDAO.find(1L, 1L)).thenReturn(existing);

        assertThrows(InsufficientStockException.class, () -> cartService.add(1L, 1L, 2));
        verify(cartDAO, never()).addItem(any());
    }

    @Test
    void addStoresNewItem() {
        when(productDAO.findById(1L)).thenReturn(Optional.of(product(1L, 10)));
        when(cartDAO.find(1L, 1L)).thenReturn(null);

        cartService.add(1L, 1L, 2);

        verify(cartDAO).addItem(any(CartItem.class));
    }

    @Test
    void updateQuantityThrowsWhenItemNotInCart() {
        when(cartDAO.findByUserId(1L)).thenReturn(List.of());
        assertThrows(NotFoundException.class, () -> cartService.updateQuantity(1L, 7L, 2));
    }

    @Test
    void updateQuantityThrowsWhenExceedingStock() {
        CartItem item = new CartItem(1L, 1L, 1);
        item.setId(7L);
        item.setProduct(product(1L, 2));
        when(cartDAO.findByUserId(1L)).thenReturn(List.of(item));

        assertThrows(InsufficientStockException.class, () -> cartService.updateQuantity(1L, 7L, 3));
        verify(cartDAO, never()).updateQuantity(anyLong(), anyLong(), anyInt());
    }

    @Test
    void updateQuantityUpdatesWithinStock() {
        CartItem item = new CartItem(1L, 1L, 1);
        item.setId(7L);
        item.setProduct(product(1L, 10));
        when(cartDAO.findByUserId(1L)).thenReturn(List.of(item));

        cartService.updateQuantity(1L, 7L, 5);

        verify(cartDAO).updateQuantity(7L, 1L, 5);
    }

    @Test
    void clearRemovesEveryItem() {
        CartItem a = new CartItem(1L, 1L, 1);
        a.setId(1L);
        CartItem b = new CartItem(1L, 2L, 3);
        b.setId(2L);
        when(cartDAO.findByUserId(1L)).thenReturn(List.of(a, b));

        cartService.clear(1L);

        verify(cartDAO).removeItem(1L, 1L);
        verify(cartDAO).removeItem(2L, 1L);
    }

    @Test
    void lineTotalMultipliesPriceByQuantity() {
        CartItem item = new CartItem(1L, 1L, 3);
        item.setProduct(product(1L, 10));
        assertEquals(new BigDecimal("15.00"), item.getLineTotal());
    }
}