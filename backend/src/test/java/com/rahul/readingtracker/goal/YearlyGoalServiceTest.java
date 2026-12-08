package com.rahul.readingtracker.goal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.rahul.readingtracker.auth.UserRepository;
import com.rahul.readingtracker.book.UserBookRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class YearlyGoalServiceTest {
    private YearlyGoalRepository goalRepository;
    private UserRepository userRepository;
    private UserBookRepository userBookRepository;
    private YearlyGoalService goalService;

    @BeforeEach
    void setUp() {
        goalRepository = mock(YearlyGoalRepository.class);
        userRepository = mock(UserRepository.class);
        userBookRepository = mock(UserBookRepository.class);
        goalService = new YearlyGoalService(goalRepository, userRepository, userBookRepository);
    }

    @Test
    void setGoalRejectsNonPositiveTarget() {
        assertThrows(IllegalArgumentException.class, () -> goalService.setGoal(1L, 2026, 0));
    }

    @Test
    void getCompletedBooksQueriesFullCalendarYear() {
        when(userBookRepository.countFinishedByUserBetween(
                1L, LocalDate.of(2026, 1, 1), LocalDate.of(2027, 1, 1)))
                .thenReturn(4L);

        assertEquals(4, goalService.getCompletedBooks(1L, 2026));
    }
}
