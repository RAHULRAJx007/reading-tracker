package com.rahul.readingtracker.stats;

import com.rahul.readingtracker.book.Shelf;
import com.rahul.readingtracker.book.UserBook;
import com.rahul.readingtracker.book.UserBookRepository;
import com.rahul.readingtracker.progress.ReadingProgressRepository;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StatsService {
    private final UserBookRepository userBookRepository;
    private final ReadingProgressRepository progressRepository;

    public StatsService(
            UserBookRepository userBookRepository,
            ReadingProgressRepository progressRepository) {
        this.userBookRepository = userBookRepository;
        this.progressRepository = progressRepository;
    }

    @Transactional(readOnly = true)
    public List<MonthlyStats> monthly(Long userId, int year) {
        if (year < 2000 || year > 2200) {
            throw new IllegalArgumentException("Year must be between 2000 and 2200");
        }

        return java.util.stream.IntStream.rangeClosed(1, 12)
                .mapToObj(month -> {
                    LocalDate monthStart = LocalDate.of(year, month, 1);
                    LocalDate nextMonth = monthStart.plusMonths(1);
                    OffsetDateTime from = monthStart.atStartOfDay().atOffset(ZoneOffset.UTC);
                    OffsetDateTime to = nextMonth.atStartOfDay().atOffset(ZoneOffset.UTC);

                    long books = userBookRepository
                            .countByUserIdAndShelfAndFinishedAtGreaterThanEqualAndFinishedAtLessThan(
                                    userId, Shelf.READ, monthStart, nextMonth);
                    long pages = progressRepository.sumPagesReadBetween(userId, from, to);

                    return new MonthlyStats(month, Math.toIntExact(books), Math.toIntExact(pages));
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public Double averageRating(Long userId) {
        List<UserBook> rated = userBookRepository.findByUserIdAndRatingIsNotNull(userId);
        return rated.stream()
                .mapToInt(UserBook::getRating)
                .average()
                .orElse(0.0);
    }

    public record MonthlyStats(int month, int booksFinished, int pagesRead) {}
}