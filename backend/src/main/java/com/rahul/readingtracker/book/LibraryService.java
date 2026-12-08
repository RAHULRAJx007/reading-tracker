package com.rahul.readingtracker.book;

import com.rahul.readingtracker.common.NotFoundException;
import com.rahul.readingtracker.progress.ReadingProgress;
import com.rahul.readingtracker.progress.ReadingProgressRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles shelf transitions, reading progress updates, ratings, and library search.
 */
@Service
public class LibraryService {
    private final UserBookRepository userBookRepository;
    private final ReadingProgressRepository progressRepository;

    public LibraryService(
            UserBookRepository userBookRepository,
            ReadingProgressRepository progressRepository) {
        this.userBookRepository = userBookRepository;
        this.progressRepository = progressRepository;
    }

    @Transactional
    public UserBook moveToShelf(Long userId, Long userBookId, Shelf shelf) {
        UserBook userBook = findOwnedBook(userBookId, userId);
        userBook.changeShelf(shelf);
        return userBook;
    }

    @Transactional
    public UserBook updateProgress(Long userId, Long userBookId, Integer page) {
        if (page == null || page < 0) {
            throw new IllegalArgumentException("Page must be nonnegative");
        }

        UserBook userBook = findOwnedBook(userBookId, userId);

        if (page > userBook.getBook().getTotalPages()) {
            throw new IllegalArgumentException("Page must be between 0 and the book's total pages");
        }

        if (userBook.getShelf() == Shelf.READ) {
            throw new IllegalStateException("A finished book's progress cannot be changed");
        }

        // Only count forward page deltas toward monthly pages-read stats.
        int pagesRead = Math.max(0, page - userBook.getCurrentPage());
        userBook.updateProgress(page, LocalDate.now());
        progressRepository.save(new ReadingProgress(userBook, page, pagesRead));
        return userBook;
    }

    @Transactional
    public UserBook rateFinishedBook(Long userId, Long userBookId, Integer rating, String review) {
        UserBook userBook = findOwnedBook(userBookId, userId);

        if (rating == null || rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        String normalizedReview = (review == null || review.isBlank()) ? null : review.trim();
        userBook.rate(rating, normalizedReview);
        return userBook;
    }

    @Transactional(readOnly = true)
    public Page<UserBook> searchLibrary(
            Long userId,
            Shelf shelf,
            Integer rating,
            String author,
            String search,
            Pageable pageable) {
        if (rating != null && (rating < 1 || rating > 5)) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        return userBookRepository.searchLibrary(
                userId,
                shelf,
                rating,
                blankToNull(author),
                blankToNull(search),
                pageable
        );
    }

    @Transactional(readOnly = true)
    public List<ReadingProgress> progressHistory(Long userId, Long userBookId) {
        if (!userBookRepository.existsByIdAndUserId(userBookId, userId)) {
            throw new NotFoundException("Book not found");
        }

        return progressRepository
                .findAllByUserBookIdAndUserBookUserIdOrderByRecordedAtAsc(userBookId, userId);
    }

    private UserBook findOwnedBook(Long userBookId, Long userId) {
        return userBookRepository.findByIdAndUserId(userBookId, userId)
                .orElseThrow(() -> new NotFoundException("Book not found"));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}