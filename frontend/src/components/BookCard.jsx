import { useState } from "react";
import { api } from "../api";
import { SHELVES, SHELF_LABELS } from "../constants/shelves";

export default function BookCard({ book, token, onUpdateBook }) {
  const [pageInput, setPageInput] = useState(book.currentPage);
  const [ratingInput, setRatingInput] = useState(book.rating ?? 5);
  const [reviewInput, setReviewInput] = useState(book.review ?? "");
  const [showHistory, setShowHistory] = useState(false);
  const [history, setHistory] = useState([]);
  const [historyLoading, setHistoryLoading] = useState(false);
  const [historyError, setHistoryError] = useState("");

  // Sync controlled inputs if the parent reloads updated book data.
  const [syncedBook, setSyncedBook] = useState(book);
  if (syncedBook !== book) {
    setSyncedBook(book);
    setPageInput(book.currentPage);
    setRatingInput(book.rating ?? 5);
    setReviewInput(book.review ?? "");
  }

  const percent = book.progressPercent ?? Math.round((book.currentPage / book.totalPages) * 100);

  async function toggleHistory() {
    if (showHistory) {
      setShowHistory(false);
      return;
    }

    setShowHistory(true);
    setHistoryLoading(true);
    setHistoryError("");
    try {
      const entries = await api(`/api/library/${book.userBookId}/progress`, { token });
      setHistory(entries);
    } catch (requestError) {
      setHistoryError(requestError.message);
    } finally {
      setHistoryLoading(false);
    }
  }

  async function handleProgressSubmit(event) {
    event.preventDefault();
    await onUpdateBook(book, "progress", { currentPage: Number(pageInput) });
    if (showHistory) {
      const entries = await api(`/api/library/${book.userBookId}/progress`, { token });
      setHistory(entries);
    }
  }

  function handleRatingSubmit(event) {
    event.preventDefault();
    onUpdateBook(book, "rating", {
      rating: Number(ratingInput),
      review: reviewInput,
    });
  }

  return (
    <article className="book-card">
      <div className="cover">
        {book.coverUrl ? <img src={book.coverUrl} alt="" /> : <span>{book.title.slice(0, 1)}</span>}
      </div>
      <div className="book-info">
        <div className="book-meta-row">
          <span className={`shelf-tag ${book.shelf.toLowerCase()}`}>
            {SHELF_LABELS[book.shelf]}
          </span>
          {(book.startedAt || book.finishedAt) && (
            <span className="book-dates">
              {book.startedAt && `Started ${book.startedAt}`}
              {book.startedAt && book.finishedAt && " · "}
              {book.finishedAt && `Finished ${book.finishedAt}`}
            </span>
          )}
        </div>

        <h3>{book.title}</h3>
        <p className="muted">{book.author}</p>

        <div className="book-progress">
          <span>{book.currentPage} of {book.totalPages} pages</span>
          <span>{percent}%</span>
        </div>
        <div className="mini-track">
          <span style={{ width: `${Math.min(100, percent)}%` }} />
        </div>

        <div className="book-actions">
          {book.shelf !== "READ" && (
            <form onSubmit={handleProgressSubmit}>
              <input
                aria-label={`Current page for ${book.title}`}
                type="number"
                min="0"
                max={book.totalPages}
                value={pageInput}
                onChange={(event) => setPageInput(event.target.value)}
                required
              />
              <button className="secondary-button">Update page</button>
            </form>
          )}

          <div className="shelf-history-row">
            <select
              aria-label={`Shelf for ${book.title}`}
              value={book.shelf}
              onChange={(event) => onUpdateBook(book, "shelf", { shelf: event.target.value })}
            >
              {SHELVES.map((shelf) => (
                <option key={shelf} value={shelf}>
                  {SHELF_LABELS[shelf]}
                </option>
              ))}
            </select>
            <button
              type="button"
              className="secondary-button"
              onClick={toggleHistory}
            >
              {showHistory ? "Hide history" : "History"}
            </button>
          </div>

          {book.shelf === "READ" && (
            <form onSubmit={handleRatingSubmit}>
              <select
                aria-label={`Rating for ${book.title}`}
                value={ratingInput}
                onChange={(event) => setRatingInput(event.target.value)}
              >
                {[5, 4, 3, 2, 1].map((rating) => (
                  <option key={rating} value={rating}>
                    {rating} stars
                  </option>
                ))}
              </select>
              <input
                aria-label={`Review for ${book.title}`}
                value={reviewInput}
                onChange={(event) => setReviewInput(event.target.value)}
                placeholder="A short review"
                maxLength={5000}
              />
              <button className="secondary-button">Save review</button>
            </form>
          )}
        </div>

        {showHistory && (
          <div className="progress-history">
            {historyLoading && <p className="muted">Loading history…</p>}
            {historyError && <p className="error-message">{historyError}</p>}
            {!historyLoading && !historyError && history.length === 0 && (
              <p className="muted">No progress updates recorded yet.</p>
            )}
            {!historyLoading && history.length > 0 && (
              <ul>
                {history.map((entry, index) => (
                  <li key={`${entry.recordedAt}-${index}`}>
                    <span>
                      Page {entry.currentPage}
                      {entry.pagesRead > 0 ? ` (+${entry.pagesRead})` : ""}
                    </span>
                    <span>{new Date(entry.recordedAt).toLocaleDateString()}</span>
                  </li>
                ))}
              </ul>
            )}
          </div>
        )}
      </div>
    </article>
  );
}
