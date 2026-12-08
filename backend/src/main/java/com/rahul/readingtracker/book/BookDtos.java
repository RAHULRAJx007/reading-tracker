package com.rahul.readingtracker.book;

import com.rahul.readingtracker.progress.ReadingProgress;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public final class BookDtos {
    private BookDtos() {}

    public record AddBookRequest(
            @NotBlank @Size(max = 255) String title,
            @NotBlank @Size(max = 255) String author,
            @NotNull @Positive Integer totalPages,
            @Size(max = 2000) String coverUrl,
            @NotNull Shelf shelf
    ) {}

    public record MoveShelfRequest(@NotNull Shelf shelf) {}

    public record ProgressRequest(@NotNull @Min(0) Integer currentPage) {}

    public record RateRequest(
            @NotNull @Min(1) @Max(5) Integer rating,
            @Size(max = 5000) String review
    ) {}

    public record ProgressResponse(
            Integer currentPage,
            Integer pagesRead,
            OffsetDateTime recordedAt
    ) {
        static ProgressResponse from(ReadingProgress progress) {
            return new ProgressResponse(
                    progress.getCurrentPage(),
                    progress.getPagesRead(),
                    progress.getRecordedAt()
            );
        }
    }

    public record BookResponse(
            Long userBookId,
            Long bookId,
            String title,
            String author,
            Integer totalPages,
            String coverUrl,
            Shelf shelf,
            Integer currentPage,
            int progressPercent,
            LocalDate startedAt,
            LocalDate finishedAt,
            Integer rating,
            String review
    ) {
        static BookResponse from(UserBook item) {
            Book book = item.getBook();
            return new BookResponse(
                    item.getId(),
                    book.getId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getTotalPages(),
                    book.getCoverUrl(),
                    item.getShelf(),
                    item.getCurrentPage(),
                    item.getProgressPercent(),
                    item.getStartedAt(),
                    item.getFinishedAt(),
                    item.getRating(),
                    item.getReview()
            );
        }
    }
}
