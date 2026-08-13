package com.janathulfrathose.janathulfrathosemart.service;

import com.janathulfrathose.janathulfrathosemart.dao.OrderItemDAO;
import com.janathulfrathose.janathulfrathosemart.dao.ReviewDAO;
import com.janathulfrathose.janathulfrathosemart.exception.AuthorizationException;
import com.janathulfrathose.janathulfrathosemart.exception.NotFoundException;
import com.janathulfrathose.janathulfrathosemart.exception.ValidationException;
import com.janathulfrathose.janathulfrathosemart.model.Review;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewDAO reviewDAO;

    @Mock
    private OrderItemDAO orderItemDAO;

    private ReviewService reviewService;

    @BeforeEach
    void setUp() {
        reviewService = new ReviewService(reviewDAO, orderItemDAO);
    }

    @Test
    void createRejectsNonBuyer() {
        when(orderItemDAO.hasPurchased(5L, 1L)).thenReturn(false);
        assertThrows(AuthorizationException.class,
                () -> reviewService.create(5L, 1L, "5", "Great product"));
        verify(reviewDAO, never()).insert(any());
    }

    @Test
    void createRejectsDuplicateReview() {
        when(orderItemDAO.hasPurchased(5L, 1L)).thenReturn(true);
        when(reviewDAO.exists(1L, 5L)).thenReturn(true);
        assertThrows(ValidationException.class,
                () -> reviewService.create(5L, 1L, "5", "Again"));
        verify(reviewDAO, never()).insert(any());
    }

    @Test
    void createRejectsOutOfRangeRating() {
        assertThrows(ValidationException.class,
                () -> reviewService.create(5L, 1L, "9", "comment"));
        verify(orderItemDAO, never()).hasPurchased(anyLong(), anyLong());
    }

    @Test
    void createInsertsValidReview() {
        when(orderItemDAO.hasPurchased(5L, 1L)).thenReturn(true);
        when(reviewDAO.exists(1L, 5L)).thenReturn(false);
        when(reviewDAO.insert(any(Review.class))).thenAnswer(inv -> {
            Review r = inv.getArgument(0);
            r.setId(7L);
            return r;
        });

        Review review = reviewService.create(5L, 1L, "4", "  Nice item  ");

        assertEquals(4, review.getRating());
        assertEquals("Nice item", review.getComment());
        assertEquals(5L, review.getUserId());
    }

    @Test
    void createStoresNullCommentWhenBlank() {
        when(orderItemDAO.hasPurchased(5L, 1L)).thenReturn(true);
        when(reviewDAO.exists(1L, 5L)).thenReturn(false);
        when(reviewDAO.insert(any(Review.class))).thenAnswer(inv -> inv.getArgument(0));

        Review review = reviewService.create(5L, 1L, "5", "   ");

        assertEquals(null, review.getComment());
    }

    @Test
    void deleteThrowsWhenMissing() {
        when(reviewDAO.delete(1L)).thenReturn(false);
        assertThrows(NotFoundException.class, () -> reviewService.delete(1L));
    }

    @Test
    void deleteRemovesExistingReview() {
        when(reviewDAO.delete(1L)).thenReturn(true);
        reviewService.delete(1L);
        verify(reviewDAO).delete(1L);
    }
}