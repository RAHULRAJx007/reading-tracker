import { useState } from "react";
import { SHELVES, SHELF_LABELS } from "../constants/shelves";

const INITIAL_FORM = {
  title: "",
  author: "",
  totalPages: "",
  coverUrl: "",
  shelf: "WANT_TO_READ",
};

export default function AddBookForm({ onAddBook }) {
  const [form, setForm] = useState(INITIAL_FORM);

  async function handleSubmit(event) {
    event.preventDefault();
    const added = await onAddBook({
      ...form,
      totalPages: Number(form.totalPages),
    });
    if (added) {
      setForm(INITIAL_FORM);
    }
  }

  return (
    <details className="add-book-panel">
      <summary>+ Add a book</summary>
      <form className="add-book-form" onSubmit={handleSubmit}>
        <input
          placeholder="Title"
          required
          maxLength={255}
          value={form.title}
          onChange={(event) => setForm({ ...form, title: event.target.value })}
        />
        <input
          placeholder="Author"
          required
          maxLength={255}
          value={form.author}
          onChange={(event) => setForm({ ...form, author: event.target.value })}
        />
        <input
          placeholder="Total pages"
          required
          type="number"
          min="1"
          value={form.totalPages}
          onChange={(event) => setForm({ ...form, totalPages: event.target.value })}
        />
        <input
          placeholder="Cover image URL (optional)"
          type="url"
          value={form.coverUrl}
          onChange={(event) => setForm({ ...form, coverUrl: event.target.value })}
        />
        <select
          aria-label="Initial shelf"
          value={form.shelf}
          onChange={(event) => setForm({ ...form, shelf: event.target.value })}
        >
          {SHELVES.map((shelf) => (
            <option key={shelf} value={shelf}>
              {SHELF_LABELS[shelf]}
            </option>
          ))}
        </select>
        <button className="primary-button">Add to library</button>
      </form>
    </details>
  );
}
