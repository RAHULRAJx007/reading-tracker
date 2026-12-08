package com.rahul.readingtracker.book;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.rahul.readingtracker.auth.User;
import com.rahul.readingtracker.common.NotFoundException;
import com.rahul.readingtracker.progress.ReadingProgress;
import com.rahul.readingtracker.progress.ReadingProgressRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class LibraryServiceTest {
    private UserBookRepository userBookRepository;
    private ReadingProgressRepository progressRepository;
    private LibraryService libraryService;

    @BeforeEach
    void setUp() {
        userBookRepository = mock(UserBookRepository.class);
        progressRepository = mock(ReadingProgressRepository.class);
        libraryService = new LibraryService(userBookRepository, progressRepository);
    }

    @Test
    void rejectsNegativePageBeforeDatabaseAccess() {
        assertThrows(
                IllegalArgumentException.class,
                () -> libraryService.updateProgress(1L, 10L, -1));
        verifyNoInteractions(userBookRepository, progressRepository);
    }

    @Test
    void rejectsPageAboveBookTotalPages() {
        UserBook userBook = sampleUserBook(Shelf.CURRENTLY_READING, 250);
        when(userBookRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(userBook));

        assertThrows(
                IllegalArgumentException.class,
                () -> libraryService.updateProgress(1L, 10L, 251));

        verify(progressRepository, never()).save(any());
    }

    @Test
    void rejectsProgressUpdateOnFinishedBook() {
        UserBook userBook = sampleUserBook(Shelf.READ, 300);
        when(userBookRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(userBook));

        assertThrows(
                IllegalStateException.class,
                () -> libraryService.updateProgress(1L, 10L, 150));

        verify(progressRepository, never()).save(any());
    }

    @Test
    void recordsProgressAndMarksBookReadWhenTotalPagesReached() {
        UserBook userBook = sampleUserBook(Shelf.CURRENTLY_READING, 200);
        when(userBookRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(userBook));

        UserBook updated = libraryService.updateProgress(1L, 10L, 200);

        assertEquals(Shelf.READ, updated.getShelf());
        assertEquals(200, updated.getCurrentPage());
        assertEquals(100, updated.getProgressPercent());
        assertNotNull(updated.getStartedAt());
        assertNotNull(updated.getFinishedAt());

        ArgumentCaptor<ReadingProgress> captor = ArgumentCaptor.forClass(ReadingProgress.class);
        verify(progressRepository).save(captor.capture());
        assertEquals(200, captor.getValue().getCurrentPage());
        assertEquals(200, captor.getValue().getPagesRead());
    }

    @Test
    void moveToShelfSetsStartAndFinishDates() {
        UserBook userBook = sampleUserBook(Shelf.WANT_TO_READ, 180);
        when(userBookRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(userBook));

        UserBook moved = libraryService.moveToShelf(1L, 10L, Shelf.READ);

        assertEquals(Shelf.READ, moved.getShelf());
        assertEquals(180, moved.getCurrentPage());
        assertNotNull(moved.getStartedAt());
        assertNotNull(moved.getFinishedAt());
    }

    @Test
    void moveToShelfRejectsBookNotOwnedByUser() {
        when(userBookRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> libraryService.moveToShelf(1L, 10L, Shelf.READ));

        verify(userBookRepository).findByIdAndUserId(10L, 1L);
        verifyNoInteractions(progressRepository);
    }

    @Test
    void rateFinishedBookRejectsInvalidRating() {
        UserBook userBook = sampleUserBook(Shelf.READ, 200);
        when(userBookRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(userBook));

        assertThrows(
                IllegalArgumentException.class,
                () -> libraryService.rateFinishedBook(1L, 10L, 6, "Review"));
    }

    @Test
    void rateFinishedBookRejectsUnfinishedBook() {
        UserBook userBook = sampleUserBook(Shelf.CURRENTLY_READING, 200);
        when(userBookRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(userBook));

        assertThrows(
                IllegalStateException.class,
                () -> libraryService.rateFinishedBook(1L, 10L, 5, "Great so far"));
    }

    private UserBook sampleUserBook(Shelf shelf, int totalPages) {
        User user = new User("Reader", "reader@example.com", "hashed");
        Book book = new Book("Sample Book", "Sample Author", totalPages, null);
        return new UserBook(user, book, shelf);
    }
}
