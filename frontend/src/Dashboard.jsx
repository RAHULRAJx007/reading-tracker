import { useCallback, useEffect, useState } from "react";
import { api } from "./api";
import AddBookForm from "./components/AddBookForm";
import BookCard from "./components/BookCard";
import LibraryFilters from "./components/LibraryFilters";
import OverviewSection from "./components/OverviewSection";

const PAGE_SIZE = 10;

export default function Dashboard({ session, onLogout }) {
  const token = session.accessToken;
  const [year] = useState(() => new Date().getFullYear());
  const [books, setBooks] = useState([]);
  const [totalBooks, setTotalBooks] = useState(0);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [goal, setGoal] = useState(null);
  const [monthly, setMonthly] = useState([]);
  const [average, setAverage] = useState(0);
  const [filter, setFilter] = useState({ shelf: "", search: "", author: "", rating: "" });
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [loading, setLoading] = useState(false);

  const fetchDashboardData = useCallback(async () => {
    const query = new URLSearchParams({
      page: String(page),
      size: String(PAGE_SIZE),
    });
    Object.entries(filter).forEach(([key, value]) => {
      if (value) {
        query.set(key, value);
      }
    });

    const [library, goalData, monthlyData, ratingData] = await Promise.all([
      api(`/api/library?${query}`, { token }),
      api(`/api/goals/${year}`, { token }),
      api(`/api/stats/monthly?year=${year}`, { token }),
      api("/api/stats/average-rating", { token }),
    ]);

    return { library, goalData, monthlyData, ratingData };
  }, [token, year, page, filter]);

  const reload = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      const { library, goalData, monthlyData, ratingData } = await fetchDashboardData();
      setBooks(library.content ?? []);
      setTotalBooks(library.totalElements ?? 0);
      setTotalPages(Math.max(1, library.totalPages ?? 1));
      setGoal(goalData);
      setMonthly(monthlyData);
      setAverage(ratingData.value ?? 0);
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setLoading(false);
    }
  }, [fetchDashboardData]);

  useEffect(() => {
    let active = true;

    fetchDashboardData()
      .then(({ library, goalData, monthlyData, ratingData }) => {
        if (!active) {
          return;
        }
        setBooks(library.content ?? []);
        setTotalBooks(library.totalElements ?? 0);
        setTotalPages(Math.max(1, library.totalPages ?? 1));
        setGoal(goalData);
        setMonthly(monthlyData);
        setAverage(ratingData.value ?? 0);
        setError("");
      })
      .catch((requestError) => {
        if (active) {
          setError(requestError.message);
        }
      });

    return () => {
      active = false;
    };
  }, [fetchDashboardData]);

  function handleFilterChange(nextFilter) {
    setPage(0);
    setFilter(nextFilter);
  }

  async function addBook(payload) {
    setError("");
    setNotice("");
    try {
      await api("/api/library", {
        token,
        method: "POST",
        body: JSON.stringify(payload),
      });
      setPage(0);
      setNotice("Book added to your library.");
      await reload();
      return true;
    } catch (requestError) {
      setError(requestError.message);
      return false;
    }
  }

  async function updateBook(book, path, body) {
    setError("");
    setNotice("");
    try {
      await api(`/api/library/${book.userBookId}/${path}`, {
        token,
        method: "PATCH",
        body: JSON.stringify(body),
      });
      setNotice("Your library was updated.");
      await reload();
    } catch (requestError) {
      setError(requestError.message);
    }
  }

  async function saveGoal(targetBooks) {
    setError("");
    setNotice("");
    try {
      const result = await api(`/api/goals/${year}?targetBooks=${targetBooks}`, {
        token,
        method: "POST",
      });
      setGoal(result);
      setNotice("Reading goal saved.");
    } catch (requestError) {
      setError(requestError.message);
    }
  }

  return (
    <main className="dashboard">
      <header className="dash-header">
        <a className="brand" href="/">Leafline</a>
        <div className="profile">
          <span>{session.name}</span>
          <button className="quiet-button" onClick={onLogout}>Sign out</button>
        </div>
      </header>

      <section className="dash-heading">
        <div>
          <p className="eyebrow">YOUR READING SPACE</p>
          <h1>A good day to turn a page.</h1>
          <p className="muted">Your reading, gathered in one quiet place.</p>
        </div>
        <div className="stat-pill">
          <strong>{totalBooks}</strong>
          <span>books in view</span>
        </div>
      </section>

      <OverviewSection
        year={year}
        goal={goal}
        average={average}
        monthly={monthly}
        onSaveGoal={saveGoal}
      />

      <section className="library-section">
        <div className="library-heading">
          <div>
            <p className="eyebrow">YOUR SHELVES</p>
            <h2>My library</h2>
          </div>
        </div>

        <LibraryFilters filter={filter} onChange={handleFilterChange} />

        {(error || notice) && (
          <p className={error ? "alert error-message" : "alert success-message"} role="status">
            {error || notice}
          </p>
        )}

        <div className="book-grid">
          {books.map((book) => (
            <BookCard
              key={book.userBookId}
              book={book}
              token={token}
              onUpdateBook={updateBook}
            />
          ))}
          {!loading && books.length === 0 && (
            <p className="empty-state">No books match those filters yet. Add one below.</p>
          )}
        </div>

        {totalPages > 1 && (
          <div className="pagination-bar">
            <button
              type="button"
              className="secondary-button"
              disabled={page === 0}
              onClick={() => setPage((current) => Math.max(0, current - 1))}
            >
              Previous
            </button>
            <span className="muted">
              Page {page + 1} of {totalPages}
            </span>
            <button
              type="button"
              className="secondary-button"
              disabled={page + 1 >= totalPages}
              onClick={() => setPage((current) => current + 1)}
            >
              Next
            </button>
          </div>
        )}

        <AddBookForm onAddBook={addBook} />
      </section>

      {loading && <div className="loading-note">Gathering your library…</div>}
    </main>
  );
}
