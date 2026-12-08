package com.rahul.readingtracker.stats;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.rahul.readingtracker.book.Shelf;
import com.rahul.readingtracker.book.UserBookRepository;
import com.rahul.readingtracker.progress.ReadingProgressRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StatsServiceTest {
    private UserBookRepository userBookRepository;
    private ReadingProgressRepository progressRepository;
    private StatsService statsService;

    @BeforeEach
    void setUp() {
        userBookRepository = mock(UserBookRepository.class);
        progressRepository = mock(ReadingProgressRepository.class);
        statsService = new StatsService(userBookRepository, progressRepository);
    }

    @Test
    void monthlyReturnsTwelveMonthsWithAggregatedCounts() {
        when(userBookRepository.countByUserIdAndShelfAndFinishedAtGreaterThanEqualAndFinishedAtLessThan(
                eq(1L), eq(Shelf.READ), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(0L);
        when(userBookRepository.countByUserIdAndShelfAndFinishedAtGreaterThanEqualAndFinishedAtLessThan(
                1L, Shelf.READ, LocalDate.of(2026, 3, 1), LocalDate.of(2026, 4, 1)))
                .thenReturn(2L);
        when(progressRepository.sumPagesReadBetween(eq(1L), any(), any())).thenReturn(0L);

        List<StatsService.MonthlyStats> result = statsService.monthly(1L, 2026);

        assertEquals(12, result.size());
        assertEquals(2, result.get(2).booksFinished());
    }

    @Test
    void monthlyRejectsOutOfRangeYear() {
        assertThrows(IllegalArgumentException.class, () -> statsService.monthly(1L, 1999));
    }

    @Test
    void averageRatingReturnsZeroWhenNoBooksRated() {
        when(userBookRepository.findByUserIdAndRatingIsNotNull(1L)).thenReturn(List.of());

        assertEquals(0.0, statsService.averageRating(1L));
    }
}
