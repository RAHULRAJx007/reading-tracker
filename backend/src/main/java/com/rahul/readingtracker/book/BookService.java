package com.rahul.readingtracker.book;

import com.rahul.readingtracker.auth.User;
import com.rahul.readingtracker.auth.UserRepository;
import com.rahul.readingtracker.common.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {
    private final BookRepository bookRepository;
    private final UserBookRepository userBookRepository;
    private final UserRepository userRepository;

    public BookService(
            BookRepository bookRepository,
            UserBookRepository userBookRepository,
            UserRepository userRepository) {
        this.bookRepository = bookRepository;
        this.userBookRepository = userBookRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public UserBook addBookToShelf(
            Long userId,
            String title,
            String author,
            Integer totalPages,
            String coverUrl,
            Shelf shelf) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        String normalizedCoverUrl = (coverUrl == null || coverUrl.isBlank()) ? null : coverUrl.trim();
        Book book = bookRepository.save(
                new Book(title.trim(), author.trim(), totalPages, normalizedCoverUrl));
        return userBookRepository.save(new UserBook(user, book, shelf));
    }
}