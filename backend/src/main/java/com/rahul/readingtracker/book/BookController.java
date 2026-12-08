package com.rahul.readingtracker.book;

import com.rahul.readingtracker.config.CurrentUser;
import com.rahul.readingtracker.progress.ReadingProgress;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/library")
public class BookController {
    private final BookService bookService;
    private final LibraryService libraryService;
    private final CurrentUser currentUser;

    public BookController(
            BookService bookService,
            LibraryService libraryService,
            CurrentUser currentUser) {
        this.bookService = bookService;
        this.libraryService = libraryService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public Page<BookDtos.BookResponse> listLibrary(
            Authentication authentication,
            @RequestParam(required = false) Shelf shelf,
            @RequestParam(required = false) Integer rating,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Page must be nonnegative and size must be between 1 and 100");
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return libraryService.searchLibrary(
                        currentUser.id(authentication), shelf, rating, author, search, pageable)
                .map(BookDtos.BookResponse::from);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookDtos.BookResponse addBook(
            Authentication authentication,
            @Valid @RequestBody BookDtos.AddBookRequest request) {
        UserBook item = bookService.addBookToShelf(
                currentUser.id(authentication),
                request.title(),
                request.author(),
                request.totalPages(),
                request.coverUrl(),
                request.shelf()
        );
        return BookDtos.BookResponse.from(item);
    }

    @PatchMapping("/{userBookId}/shelf")
    public BookDtos.BookResponse moveShelf(
            Authentication authentication,
            @PathVariable Long userBookId,
            @Valid @RequestBody BookDtos.MoveShelfRequest request) {
        return BookDtos.BookResponse.from(
                libraryService.moveToShelf(currentUser.id(authentication), userBookId, request.shelf())
        );
    }

    @GetMapping("/{userBookId}/progress")
    public List<BookDtos.ProgressResponse> progressHistory(
            Authentication authentication,
            @PathVariable Long userBookId) {
        return libraryService.progressHistory(currentUser.id(authentication), userBookId)
                .stream()
                .map(BookDtos.ProgressResponse::from)
                .toList();
    }

    @PatchMapping("/{userBookId}/progress")
    public BookDtos.BookResponse updateProgress(
            Authentication authentication,
            @PathVariable Long userBookId,
            @Valid @RequestBody BookDtos.ProgressRequest request) {
        return BookDtos.BookResponse.from(
                libraryService.updateProgress(currentUser.id(authentication), userBookId, request.currentPage())
        );
    }

    @PatchMapping("/{userBookId}/rating")
    public BookDtos.BookResponse rateBook(
            Authentication authentication,
            @PathVariable Long userBookId,
            @Valid @RequestBody BookDtos.RateRequest request) {
        return BookDtos.BookResponse.from(
                libraryService.rateFinishedBook(
                        currentUser.id(authentication),
                        userBookId,
                        request.rating(),
                        request.review()
                )
        );
    }
}
