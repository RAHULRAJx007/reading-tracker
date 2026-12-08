package com.rahul.readingtracker.book;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, length = 255)
    private String author;

    @Column(name = "total_pages", nullable = false)
    private Integer totalPages;

    @Column(name = "cover_url")
    private String coverUrl;

    protected Book() {}

    public Book(String title, String author, Integer totalPages, String coverUrl) {
        this.title = title;
        this.author = author;
        this.totalPages = totalPages;
        this.coverUrl = coverUrl;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public Integer getTotalPages() { return totalPages; }
    public String getCoverUrl() { return coverUrl; }
}