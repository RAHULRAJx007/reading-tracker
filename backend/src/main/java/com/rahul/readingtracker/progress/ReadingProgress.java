package com.rahul.readingtracker.progress;

import com.rahul.readingtracker.book.UserBook;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "reading_progress")
public class ReadingProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_book_id", nullable = false)
    private UserBook userBook;

    @Column(name = "current_page", nullable = false)
    private Integer currentPage;

    @Column(name = "pages_read", nullable = false)
    private Integer pagesRead = 0;

    @Column(name = "recorded_at", nullable = false)
    private OffsetDateTime recordedAt;

    protected ReadingProgress() {}

    public ReadingProgress(UserBook userBook, Integer currentPage) {
        this(userBook, currentPage, 0);
    }

    public ReadingProgress(UserBook userBook, Integer currentPage, Integer pagesRead) {
        this.userBook = userBook;
        this.currentPage = currentPage;
        this.pagesRead = pagesRead;
        this.recordedAt = OffsetDateTime.now();
    }

    public Long getId() { return id; }
    public UserBook getUserBook() { return userBook; }
    public Integer getCurrentPage() { return currentPage; }
    public Integer getPagesRead() { return pagesRead; }
    public OffsetDateTime getRecordedAt() { return recordedAt; }
}
