import { SHELVES, SHELF_LABELS } from "../constants/shelves";

export default function LibraryFilters({ filter, onChange }) {
  return (
    <div className="filter-row">
      <input
        placeholder="Search title or author"
        value={filter.search}
        onChange={(event) => onChange({ ...filter, search: event.target.value })}
      />
      <input
        placeholder="Filter author"
        value={filter.author}
        onChange={(event) => onChange({ ...filter, author: event.target.value })}
      />
      <select
        aria-label="Filter by shelf"
        value={filter.shelf}
        onChange={(event) => onChange({ ...filter, shelf: event.target.value })}
      >
        <option value="">All shelves</option>
        {SHELVES.map((shelf) => (
          <option key={shelf} value={shelf}>
            {SHELF_LABELS[shelf]}
          </option>
        ))}
      </select>
      <select
        aria-label="Filter by rating"
        value={filter.rating}
        onChange={(event) => onChange({ ...filter, rating: event.target.value })}
      >
        <option value="">Any rating</option>
        {[5, 4, 3, 2, 1].map((rating) => (
          <option key={rating} value={rating}>
            {rating} stars
          </option>
        ))}
      </select>
    </div>
  );
}
