-- Demo account password: DemoPass123!
-- BCrypt hash generated with Spring Security's BCryptPasswordEncoder and verified
-- by logging in against POST /api/auth/login.
INSERT INTO users (name, email, password_hash)
VALUES (
    'Demo Reader',
    'demo@example.com',
    '$2a$10$3MsQzuYal2RhURMsZHYsauqRR6zQefkO.Fxzbjbabd5EQXfB///ya'
)
ON CONFLICT (email) DO NOTHING;

INSERT INTO books (title, author, total_pages, cover_url)
SELECT v.title, v.author, v.total_pages, v.cover_url
FROM (VALUES
    ('The Hobbit', 'J. R. R. Tolkien', 310, CAST(NULL AS TEXT)),
    ('Pride and Prejudice', 'Jane Austen', 432, CAST(NULL AS TEXT)),
    ('Atomic Habits', 'James Clear', 320, CAST(NULL AS TEXT))
) AS v(title, author, total_pages, cover_url)
WHERE NOT EXISTS (
    SELECT 1 FROM books b
    WHERE b.title = v.title AND b.author = v.author
);

INSERT INTO user_books (user_id, book_id, shelf, current_page, started_at, finished_at, rating, review)
SELECT u.id, b.id,
       CASE b.title
           WHEN 'The Hobbit' THEN 'CURRENTLY_READING'
           WHEN 'Pride and Prejudice' THEN 'READ'
           ELSE 'WANT_TO_READ'
       END,
       CASE b.title
           WHEN 'The Hobbit' THEN 95
           WHEN 'Pride and Prejudice' THEN 432
           ELSE 0
       END,
       CASE b.title
           WHEN 'The Hobbit' THEN CURRENT_DATE - 5
           WHEN 'Pride and Prejudice' THEN CURRENT_DATE - 20
           ELSE NULL
       END,
       CASE b.title
           WHEN 'Pride and Prejudice' THEN CURRENT_DATE - 10
           ELSE NULL
       END,
       CASE b.title
           WHEN 'Pride and Prejudice' THEN 5
           ELSE NULL
       END,
       CASE b.title
           WHEN 'Pride and Prejudice' THEN 'A delightful classic.'
           ELSE NULL
       END
FROM users u
CROSS JOIN books b
WHERE u.email = 'demo@example.com'
ON CONFLICT ON CONSTRAINT uq_user_books_user_book DO NOTHING;

INSERT INTO reading_progress (user_book_id, current_page, pages_read)
SELECT ub.id, 95, 95
FROM user_books ub
JOIN users u ON u.id = ub.user_id
JOIN books b ON b.id = ub.book_id
WHERE u.email = 'demo@example.com'
  AND b.title = 'The Hobbit'
  AND NOT EXISTS (
      SELECT 1 FROM reading_progress rp WHERE rp.user_book_id = ub.id
  );

INSERT INTO yearly_goals (user_id, goal_year, target_books)
SELECT id, EXTRACT(YEAR FROM CURRENT_DATE)::INTEGER, 12
FROM users
WHERE email = 'demo@example.com'
ON CONFLICT ON CONSTRAINT uq_yearly_goals_user_year DO NOTHING;
