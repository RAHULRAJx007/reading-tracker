# Reading Tracker

A Goodreads Lite reading tracker built with React, Spring Boot, and PostgreSQL. Users can organize books on personal shelves, record reading progress, set yearly goals, and review reading statistics.

## Features

- Register and log in with BCrypt-hashed passwords and JWT authentication.
- Add books to Want to Read, Currently Reading, or Read shelves.
- Update page progress and view a per-book progress history.
- Rate and review finished books.
- Search and filter a personal library by title, author, shelf, and rating with pagination.
- Set a yearly reading goal and view completion progress.
- View monthly pages read, books finished, and average rating.
- Keep each user’s library and statistics scoped to their account.

## Technology

- Frontend: React 19, Vite
- Backend: Spring Boot 4.x, Java 17+
- Database: PostgreSQL 14+
- Persistence: Spring Data JPA
- Database migrations: Flyway
- Authentication: Spring Security, JWT, BCrypt
- Backend tests: JUnit 5 and Mockito

> The assignment brief requested Spring Boot 3.x. This implementation uses Spring Boot 4.x, so that is a deliberate deviation from the requested stack.

## Prerequisites

- Java 17 or later
- PostgreSQL 14 or later
- Node.js 20 or later
- npm

## Database setup

Create a PostgreSQL database named `reading_tracker`. The default local configuration connects as user `postgres` on `localhost:5432`.

Do not store real passwords or JWT signing keys in source files. Set them as environment variables in the terminal used to run the backend (see `backend/.env.example`).

### PowerShell environment

```powershell
$env:DB_PASSWORD = "your-local-postgres-password"

$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
```

Keep that terminal open while the backend runs. The generated JWT secret lasts for that terminal session. If you generate a new key, existing access tokens stop working and users must sign in again.

## Run the backend

From the repository root:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Flyway runs the schema and seed migrations (`V1`–`V4`) automatically at startup. The backend listens on `http://localhost:8080`.

Run backend tests with:

```powershell
.\mvnw.cmd test
```

## Run the frontend

In a second terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open the Vite URL printed in the terminal, normally `http://localhost:5173`. The frontend sends API requests to `http://localhost:8080` by default. Set `VITE_API_BASE_URL` if the backend is hosted elsewhere.

Create a production frontend build and run the linter with:

```powershell
npm run build
npm run lint
```

## Demo account

The Flyway seed migrations (`V3` and `V4`) create a demo reader with 28 sample books across all three shelves, reading progress history, and a yearly reading goal:

- Email: `demo@example.com`
- Password: `DemoPass123!`

Use the demo account for a quick walkthrough. For security, change or remove demo credentials before deploying this application publicly.

## API overview

Registration and login are public. All other endpoints require:

```
Authorization: Bearer <access-token>
```

### Authentication

- `POST /api/auth/register` — create an account
- `POST /api/auth/login` — sign in and receive a JWT

Registration request:

```json
{
  "name": "Reader",
  "email": "reader@example.com",
  "password": "a-long-password"
}
```

Login request:

```json
{
  "email": "reader@example.com",
  "password": "a-long-password"
}
```

### Library

- `GET /api/library` — get a paginated library
  - Optional query parameters: `shelf`, `rating`, `author`, `search`, `page`, `size`
- `POST /api/library` — add a book to a shelf
- `PATCH /api/library/{userBookId}/shelf` — move a book to another shelf
- `PATCH /api/library/{userBookId}/progress` — update the current page
- `GET /api/library/{userBookId}/progress` — view progress history
- `PATCH /api/library/{userBookId}/rating` — rate and review a finished book

Example add-book request:

```json
{
  "title": "The Left Hand of Darkness",
  "author": "Ursula K. Le Guin",
  "totalPages": 304,
  "coverUrl": null,
  "shelf": "WANT_TO_READ"
}
```

### Goals and statistics

- `POST /api/goals/{year}?targetBooks=12` — set or update the yearly target
- `GET /api/goals/{year}` — get the target and books finished that year
- `GET /api/stats/monthly?year=2026` — monthly books finished and pages read
- `GET /api/stats/average-rating` — average rating for the signed-in user

## Database design

Flyway migrations are in `backend/src/main/resources/db/migration/`.

- `users` stores user accounts and BCrypt password hashes.
- `books` stores book metadata.
- `user_books` links a user to a book and stores shelf, progress, dates, rating, and review.
- `reading_progress` stores progress snapshots and page increments over time.
- `yearly_goals` stores a user’s target for each year.

The schema includes foreign keys, unique user-book and user-year constraints, shelf and rating checks, and indexes for library queries.

## Assumptions and design decisions

- Each add-book request creates a book record and links it to the signed-in user’s shelf.
- The same book record cannot be linked to the same user more than once.
- Shelf values are `WANT_TO_READ`, `CURRENTLY_READING`, and `READ`. Adding or moving a book updates `started_at`, `finished_at`, and `current_page` accordingly.
- JWTs use an environment-provided HMAC key and expire after 12 hours.
- Page updates must be between zero and the book’s total page count, and finished (`READ`) books cannot have their page progress edited.
- Monthly pages read are calculated from positive page increments recorded during that month.
- Books finished are counted in the month of their finish date.
- Validation, domain, authentication, authorization, and unexpected errors return a consistent JSON `ApiError` body across `400`, `401`, `403`, `404`, `409`, and `500` responses.
- Applied Flyway migrations should not be edited; future schema or seed changes should use a new migration.

## What I would improve with more time

- Add PostgreSQL integration tests using Testcontainers to verify full HTTP + Flyway + SQL query behavior automatically.
- Add Swagger/OpenAPI documentation and a `docker-compose.yml` for one-command startup.
- Add stretch features such as reading streaks, book notes/quotes, and CSV import.

## Tests

The backend includes 15 JUnit 5 + Mockito unit tests covering authentication (`AuthServiceTest`), shelf/progress/rating rules (`LibraryServiceTest`), yearly goal calculations (`YearlyGoalServiceTest`), and monthly/rating statistics (`StatsServiceTest`), plus `ReadingTrackerApplicationTests` (which runs when `DB_PASSWORD` is set in the environment).

## AI tool usage

AI assistance was used to plan the project and draft portions of the implementation, tests, and documentation. The developer reviewed the implementation, ran the backend tests and frontend build, and is prepared to explain the code and design decisions.
