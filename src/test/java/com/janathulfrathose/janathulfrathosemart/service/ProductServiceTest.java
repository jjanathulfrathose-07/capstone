package com.janathulfrathose.janathulfrathosemart.service;

import com.janathulfrathose.janathulfrathosemart.dao.ProductDAO;
import com.janathulfrathose.janathulfrathosemart.exception.AuthorizationException;
import com.janathulfrathose.janathulfrathosemart.exception.NotFoundException;
import com.janathulfrathose.janathulfrathosemart.exception.ValidationException;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductDAO productDAO;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productDAO);
    }

    private Product product(long id, long sellerId) {
        Product p = new Product();
        p.setId(id);
        p.setSellerId(sellerId);
        p.setName("Gadget");
        p.setPrice(new BigDecimal("10.00"));
        p.setStockQty(5);
        p.setCategory("Electronics");
        return p;
    }

    @Test
    void browseDelegatesToDao() {
        when(productDAO.search("lamp", "Home & Kitchen", 1, 12))
                .thenReturn(List.of(product(1, 2)));
        List<Product> result = productService.browse("lamp", "Home & Kitchen", 1, 12);
        assertEquals(1, result.size());
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(productDAO.findById(5L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> productService.findById(5L));
    }

    @Test
    void getOwnedRejectsAnotherSellersProduct() {
        when(productDAO.findById(5L)).thenReturn(Optional.of(product(5L, 2L)));
        assertThrows(AuthorizationException.class, () -> productService.getOwned(9L, 5L));
    }

    @Test
    void getOwnedAllowsOwnProduct() {
        when(productDAO.findById(5L)).thenReturn(Optional.of(product(5L, 2L)));
        assertEquals(5L, productService.getOwned(2L, 5L).getId());
    }

    @Test
    void createValidatesThenInserts() {
        when(productDAO.insert(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            p.setId(10L);
            return p;
        });

        Product created = productService.create(2L, "Wireless Mouse",
                "A comfortable wireless mouse.", "19.99", "30", "Electronics", "");

        assertEquals(2L, created.getSellerId());
        assertEquals(new BigDecimal("19.99"), created.getPrice());
        assertEquals(30, created.getStockQty());
        assertEquals("Electronics", created.getCategory());
    }

    @Test
    void createRejectsInvalidDataWithoutCallingDao() {
        assertThrows(ValidationException.class,
                () -> productService.create(2L, "X", "desc", "10", "5", "Electronics", null));
        verify(productDAO, never()).insert(any());
    }

    @Test
    void updateRejectsNonOwner() {
        when(productDAO.findById(5L)).thenReturn(Optional.of(product(5L, 2L)));
        assertThrows(AuthorizationException.class,
                () -> productService.update(9L, 5L, "New", "Long enough desc", "12.00", "5", "Fashion", null));
        verify(productDAO, never()).update(any());
    }

    @Test
    void deleteThrowsWhenNothingDeleted() {
        when(productDAO.delete(5L, 2L)).thenReturn(0);
        assertThrows(NotFoundException.class, () -> productService.delete(2L, 5L));
    }

    @Test
    void deleteSucceedsWhenOwned() {
        when(productDAO.delete(5L, 2L)).thenReturn(1);
        productService.delete(2L, 5L);
        verify(productDAO).delete(5L, 2L);
    }

    @Test
    void deleteAnyThrowsWhenMissing() {
        when(productDAO.deleteById(5L)).thenReturn(false);
        assertThrows(NotFoundException.class, () -> productService.deleteAny(5L));
    }

    @Test
    void deleteAnyRemovesRegardlessOfOwner() {
        when(productDAO.deleteById(5L)).thenReturn(true);
        productService.deleteAny(5L);
        verify(productDAO).deleteById(5L);
    }
}