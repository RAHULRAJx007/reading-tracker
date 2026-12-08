-- Seed 25 additional books for demo@example.com across all shelves and months
-- so pagination, filters, progress history, yearly goal, and monthly charts are populated.

WITH seed_books(title, author, total_pages, shelf, current_page, start_month, start_day, finish_month, finish_day, rating, review) AS (
    VALUES
        -- READ books spread across months of the current year
        ('Dune', 'Frank Herbert', 688, 'READ', 688, 1, 3, 1, 24, 5, 'Epic world-building and political intrigue.'),
        ('The Alchemist', 'Paulo Coelho', 208, 'READ', 208, 2, 2, 2, 14, 4, 'Simple, reflective fable about following a dream.'),
        ('Project Hail Mary', 'Andy Weir', 496, 'READ', 496, 2, 18, 3, 11, 5, 'Fast-paced sci-fi problem solving with great heart.'),
        ('Educated', 'Tara Westover', 352, 'READ', 352, 3, 15, 4, 4, 5, 'Powerful memoir about resilience and learning.'),
        ('1984', 'George Orwell', 328, 'READ', 328, 4, 10, 4, 28, 5, 'Chilling and timeless dystopian classic.'),
        ('Deep Work', 'Cal Newport', 304, 'READ', 304, 5, 5, 5, 21, 4, 'Practical habits for focused, distraction-free work.'),
        ('Circe', 'Madeline Miller', 400, 'READ', 400, 6, 1, 6, 19, 5, 'Lush retelling of Greek mythology.'),
        ('Sapiens', 'Yuval Noah Harari', 464, 'READ', 464, 7, 2, 7, 27, 4, 'Sweeping look at human history and shared myths.'),
        ('The Martian', 'Andy Weir', 387, 'READ', 387, 8, 6, 8, 22, 5, 'Funny, tense survival story on Mars.'),
        ('Thinking, Fast and Slow', 'Daniel Kahneman', 499, 'READ', 499, 9, 1, 9, 28, 4, 'Dense but rewarding tour of cognitive biases.'),
        ('Klara and the Sun', 'Kazuo Ishiguro', 307, 'READ', 307, 10, 4, 10, 18, 4, 'Quiet, moving meditation on loyalty and humanity.'),
        ('Clean Code', 'Robert C. Martin', 464, 'READ', 464, 11, 2, 11, 23, 4, 'Solid principles for keeping codebases readable.'),

        -- CURRENTLY_READING books with active progress
        ('The Midnight Library', 'Matt Haig', 304, 'CURRENTLY_READING', 180, 11, 25, NULL, NULL, NULL, NULL),
        ('Designing Data-Intensive Applications', 'Martin Kleppmann', 616, 'CURRENTLY_READING', 240, 11, 20, NULL, NULL, NULL, NULL),
        ('The Name of the Wind', 'Patrick Rothfuss', 662, 'CURRENTLY_READING', 310, 12, 1, NULL, NULL, NULL, NULL),
        ('Meditations', 'Marcus Aurelius', 256, 'CURRENTLY_READING', 96, 12, 2, NULL, NULL, NULL, NULL),
        ('The Pragmatic Programmer', 'David Thomas', 352, 'CURRENTLY_READING', 145, 12, 3, NULL, NULL, NULL, NULL),
        ('Pachinko', 'Min Jin Lee', 490, 'CURRENTLY_READING', 205, 12, 4, NULL, NULL, NULL, NULL),

        -- WANT_TO_READ books
        ('The Three-Body Problem', 'Cixin Liu', 400, 'WANT_TO_READ', 0, NULL, NULL, NULL, NULL, NULL, NULL),
        ('A Gentleman in Moscow', 'Amor Towles', 462, 'WANT_TO_READ', 0, NULL, NULL, NULL, NULL, NULL, NULL),
        ('The Brothers Karamazov', 'Fyodor Dostoevsky', 824, 'WANT_TO_READ', 0, NULL, NULL, NULL, NULL, NULL, NULL),
        ('Never Let Me Go', 'Kazuo Ishiguro', 288, 'WANT_TO_READ', 0, NULL, NULL, NULL, NULL, NULL, NULL),
        ('Zero to One', 'Peter Thiel', 224, 'WANT_TO_READ', 0, NULL, NULL, NULL, NULL, NULL, NULL),
        ('The Shadow of the Wind', 'Carlos Ruiz Zafon', 487, 'WANT_TO_READ', 0, NULL, NULL, NULL, NULL, NULL, NULL),
        ('Foundation', 'Isaac Asimov', 255, 'WANT_TO_READ', 0, NULL, NULL, NULL, NULL, NULL, NULL)
)
INSERT INTO books (title, author, total_pages, cover_url)
SELECT sb.title, sb.author, sb.total_pages, CAST(NULL AS TEXT)
FROM seed_books sb
WHERE NOT EXISTS (
    SELECT 1 FROM books b
    WHERE b.title = sb.title AND b.author = sb.author
);

WITH seed_books(title, author, total_pages, shelf, current_page, start_month, start_day, finish_month, finish_day, rating, review) AS (
    VALUES
        ('Dune', 'Frank Herbert', 688, 'READ', 688, 1, 3, 1, 24, 5, 'Epic world-building and political intrigue.'),
        ('The Alchemist', 'Paulo Coelho', 208, 'READ', 208, 2, 2, 2, 14, 4, 'Simple, reflective fable about following a dream.'),
        ('Project Hail Mary', 'Andy Weir', 496, 'READ', 496, 2, 18, 3, 11, 5, 'Fast-paced sci-fi problem solving with great heart.'),
        ('Educated', 'Tara Westover', 352, 'READ', 352, 3, 15, 4, 4, 5, 'Powerful memoir about resilience and learning.'),
        ('1984', 'George Orwell', 328, 'READ', 328, 4, 10, 4, 28, 5, 'Chilling and timeless dystopian classic.'),
        ('Deep Work', 'Cal Newport', 304, 'READ', 304, 5, 5, 5, 21, 4, 'Practical habits for focused, distraction-free work.'),
        ('Circe', 'Madeline Miller', 400, 'READ', 400, 6, 1, 6, 19, 5, 'Lush retelling of Greek mythology.'),
        ('Sapiens', 'Yuval Noah Harari', 464, 'READ', 464, 7, 2, 7, 27, 4, 'Sweeping look at human history and shared myths.'),
        ('The Martian', 'Andy Weir', 387, 'READ', 387, 8, 6, 8, 22, 5, 'Funny, tense survival story on Mars.'),
        ('Thinking, Fast and Slow', 'Daniel Kahneman', 499, 'READ', 499, 9, 1, 9, 28, 4, 'Dense but rewarding tour of cognitive biases.'),
        ('Klara and the Sun', 'Kazuo Ishiguro', 307, 'READ', 307, 10, 4, 10, 18, 4, 'Quiet, moving meditation on loyalty and humanity.'),
        ('Clean Code', 'Robert C. Martin', 464, 'READ', 464, 11, 2, 11, 23, 4, 'Solid principles for keeping codebases readable.'),
        ('The Midnight Library', 'Matt Haig', 304, 'CURRENTLY_READING', 180, 11, 25, NULL, NULL, NULL, NULL),
        ('Designing Data-Intensive Applications', 'Martin Kleppmann', 616, 'CURRENTLY_READING', 240, 11, 20, NULL, NULL, NULL, NULL),
        ('The Name of the Wind', 'Patrick Rothfuss', 662, 'CURRENTLY_READING', 310, 12, 1, NULL, NULL, NULL, NULL),
        ('Meditations', 'Marcus Aurelius', 256, 'CURRENTLY_READING', 96, 12, 2, NULL, NULL, NULL, NULL),
        ('The Pragmatic Programmer', 'David Thomas', 352, 'CURRENTLY_READING', 145, 12, 3, NULL, NULL, NULL, NULL),
        ('Pachinko', 'Min Jin Lee', 490, 'CURRENTLY_READING', 205, 12, 4, NULL, NULL, NULL, NULL),
        ('The Three-Body Problem', 'Cixin Liu', 400, 'WANT_TO_READ', 0, NULL, NULL, NULL, NULL, NULL, NULL),
        ('A Gentleman in Moscow', 'Amor Towles', 462, 'WANT_TO_READ', 0, NULL, NULL, NULL, NULL, NULL, NULL),
        ('The Brothers Karamazov', 'Fyodor Dostoevsky', 824, 'WANT_TO_READ', 0, NULL, NULL, NULL, NULL, NULL, NULL),
        ('Never Let Me Go', 'Kazuo Ishiguro', 288, 'WANT_TO_READ', 0, NULL, NULL, NULL, NULL, NULL, NULL),
        ('Zero to One', 'Peter Thiel', 224, 'WANT_TO_READ', 0, NULL, NULL, NULL, NULL, NULL, NULL),
        ('The Shadow of the Wind', 'Carlos Ruiz Zafon', 487, 'WANT_TO_READ', 0, NULL, NULL, NULL, NULL, NULL, NULL),
        ('Foundation', 'Isaac Asimov', 255, 'WANT_TO_READ', 0, NULL, NULL, NULL, NULL, NULL, NULL)
)
INSERT INTO user_books (user_id, book_id, shelf, current_page, started_at, finished_at, rating, review)
SELECT
    u.id,
    b.id,
    sb.shelf,
    sb.current_page,
    CASE WHEN sb.start_month IS NOT NULL
        THEN MAKE_DATE(EXTRACT(YEAR FROM CURRENT_DATE)::INTEGER, sb.start_month, sb.start_day)
        ELSE NULL
    END,
    CASE WHEN sb.finish_month IS NOT NULL
        THEN MAKE_DATE(EXTRACT(YEAR FROM CURRENT_DATE)::INTEGER, sb.finish_month, sb.finish_day)
        ELSE NULL
    END,
    sb.rating,
    sb.review
FROM users u
JOIN seed_books sb ON TRUE
JOIN books b ON b.title = sb.title AND b.author = sb.author
WHERE u.email = 'demo@example.com'
ON CONFLICT ON CONSTRAINT uq_user_books_user_book DO NOTHING;

-- Seed reading_progress entries for all READ and CURRENTLY_READING books added above
-- so monthly pages-read stats and per-book progress history are populated.
INSERT INTO reading_progress (user_book_id, current_page, pages_read, recorded_at)
SELECT
    ub.id,
    GREATEST(1, ub.current_page / 2),
    GREATEST(1, ub.current_page / 2),
    MAKE_TIMESTAMPTZ(
        EXTRACT(YEAR FROM ub.started_at)::INTEGER,
        EXTRACT(MONTH FROM ub.started_at)::INTEGER,
        EXTRACT(DAY FROM ub.started_at)::INTEGER,
        18, 0, 0, 'UTC'
    )
FROM user_books ub
JOIN users u ON u.id = ub.user_id
WHERE u.email = 'demo@example.com'
  AND ub.current_page > 0
  AND ub.started_at IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM reading_progress rp WHERE rp.user_book_id = ub.id
  );

INSERT INTO reading_progress (user_book_id, current_page, pages_read, recorded_at)
SELECT
    ub.id,
    ub.current_page,
    ub.current_page - GREATEST(1, ub.current_page / 2),
    MAKE_TIMESTAMPTZ(
        EXTRACT(YEAR FROM COALESCE(ub.finished_at, CURRENT_DATE))::INTEGER,
        EXTRACT(MONTH FROM COALESCE(ub.finished_at, CURRENT_DATE))::INTEGER,
        EXTRACT(DAY FROM COALESCE(ub.finished_at, CURRENT_DATE))::INTEGER,
        19, 30, 0, 'UTC'
    )
FROM user_books ub
JOIN users u ON u.id = ub.user_id
WHERE u.email = 'demo@example.com'
  AND ub.current_page > 1
  AND (
      SELECT COUNT(*) FROM reading_progress rp WHERE rp.user_book_id = ub.id
  ) = 1;
