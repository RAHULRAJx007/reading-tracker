import { useState } from "react";

export default function OverviewSection({ year, goal, average, monthly, onSaveGoal }) {
  const [goalTarget, setGoalTarget] = useState(goal?.targetBooks ?? "");
  const [prevTarget, setPrevTarget] = useState(goal?.targetBooks ?? "");

  // Keep the input synced when the saved goal loads from the API.
  const currentTarget = goal?.targetBooks ?? "";
  if (currentTarget !== prevTarget) {
    setPrevTarget(currentTarget);
    setGoalTarget(currentTarget);
  }

  const maxPages = Math.max(1, ...monthly.map((item) => item.pagesRead));
  const goalPercent = goal?.targetBooks
    ? Math.min(100, (goal.completedBooks / goal.targetBooks) * 100)
    : 0;

  function handleGoalSubmit(event) {
    event.preventDefault();
    onSaveGoal(Number(goalTarget));
  }

  return (
    <section className="overview-grid">
      <article className="panel goal-panel">
        <div className="panel-title">
          <div>
            <p className="eyebrow">YEARLY GOAL</p>
            <h2>{year} reading goal</h2>
          </div>
          <span className="goal-icon">✦</span>
        </div>
        <p className="goal-count">
          <strong>{goal?.completedBooks ?? 0}</strong>
          <span> / {goal?.targetBooks ?? "—"} books</span>
        </p>
        <div className="progress-track">
          <span style={{ width: `${goalPercent}%` }} />
        </div>
        <form className="goal-form" onSubmit={handleGoalSubmit}>
          <input
            aria-label="Target books"
            type="number"
            min="1"
            value={goalTarget}
            onChange={(event) => setGoalTarget(event.target.value)}
            placeholder="Set book target"
            required
          />
          <button className="secondary-button">Save goal</button>
        </form>
      </article>

      <article className="panel rating-panel">
        <p className="eyebrow">YOUR TASTE, IN STARS</p>
        <h2>Average rating</h2>
        <p className="rating-number">
          {average.toFixed(1)} <span>★</span>
        </p>
        <p className="muted">Across the books you’ve rated</p>
      </article>

      <article className="panel chart-panel">
        <div className="panel-title">
          <div>
            <p className="eyebrow">YOUR YEAR IN PAGES</p>
            <h2>Reading by month</h2>
          </div>
          <span className="muted">{year}</span>
        </div>
        <div className="month-chart">
          {monthly.map((item) => (
            <div
              className="month-column"
              key={item.month}
              title={`${item.pagesRead} pages · ${item.booksFinished} finished`}
            >
              <span className="bar-value">
                {item.pagesRead > 0 ? `${item.pagesRead}p` : ""}
              </span>
              <div className="bar-wrap">
                <span
                  className="bar"
                  style={{ height: `${Math.max(4, (item.pagesRead / maxPages) * 100)}%` }}
                />
              </div>
              <span className="month-label">
                {new Date(year, item.month - 1).toLocaleString("en", { month: "short" })}
              </span>
              <span className="month-books">
                {item.booksFinished > 0 ? `${item.booksFinished}b` : "—"}
              </span>
            </div>
          ))}
        </div>
        <p className="chart-footnote">
          Top label &amp; bar show pages read (p); bottom label shows books finished (b) in that month.
        </p>
      </article>
    </section>
  );
}
