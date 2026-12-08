package com.rahul.readingtracker.book;

import com.rahul.readingtracker.auth.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(
    name = "user_books",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_user_books_user_book",
        columnNames = {"user_id", "book_id"}
    )
)
public class UserBook {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Shelf shelf;

    @Column(name = "current_page", nullable = false)
    private Integer currentPage = 0;

    @Column(name = "started_at")
    private LocalDate startedAt;

    @Column(name = "finished_at")
    private LocalDate finishedAt;

    private Integer rating;

    private String review;

    @Column(name = "added_at", nullable = false)
    private OffsetDateTime addedAt;

    protected UserBook() {}

    public UserBook(User user, Book book, Shelf shelf) {
        this.user = user;
        this.book = book;
        this.addedAt = OffsetDateTime.now();
        // Initialize shelf dates and starting page consistently with shelf moves.
        changeShelf(shelf);
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Book getBook() { return book; }
    public Shelf getShelf() { return shelf; }
    public Integer getCurrentPage() { return currentPage; }
    public LocalDate getStartedAt() { return startedAt; }
    public LocalDate getFinishedAt() { return finishedAt; }
    public Integer getRating() { return rating; }
    public String getReview() { return review; }
    public OffsetDateTime getAddedAt() { return addedAt; }

    public int getProgressPercent() {
        int total = book.getTotalPages();
        if (total <= 0) {
            return 0;
        }
        return (int) Math.round((currentPage * 100.0) / total);
    }

    public void updateProgress(Integer page, LocalDate date) {
        this.currentPage = page;
        if (this.startedAt == null) {
            this.startedAt = date;
        }
        if (page.equals(book.getTotalPages())) {
            this.shelf = Shelf.READ;
            this.finishedAt = date;
        } else {
            this.shelf = Shelf.CURRENTLY_READING;
            this.finishedAt = null;
        }
    }

    public void rate(Integer rating, String review) {
        if (shelf != Shelf.READ) {
            throw new IllegalStateException("Only finished books can be rated.");
        }
        this.rating = rating;
        this.review = review;
    }

    public void changeShelf(Shelf shelf) {
        if (shelf == null) {
            throw new IllegalArgumentException("Shelf is required");
        }
        this.shelf = shelf;
        if (shelf == Shelf.WANT_TO_READ) {
            this.currentPage = 0;
            this.startedAt = null;
            this.finishedAt = null;
            this.rating = null;
            this.review = null;
        } else if (shelf == Shelf.CURRENTLY_READING && this.startedAt == null) {
            this.startedAt = LocalDate.now();
        } else if (shelf == Shelf.READ) {
            this.currentPage = book.getTotalPages();
            this.finishedAt = LocalDate.now();
            if (this.startedAt == null) {
                this.startedAt = this.finishedAt;
            }
        }
    }
}