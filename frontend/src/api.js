const API_BASE = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080";

export async function api(path, { token, ...options } = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers: {
      ...(options.body ? { "Content-Type": "application/json" } : {}),
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...options.headers,
    },
  });

  const body = response.status === 204
    ? null
    : await response.json().catch(() => null);

  if (response.status === 401 && token) {
    localStorage.removeItem("reading-tracker-session");
    window.dispatchEvent(new Event("reading-tracker-unauthorized"));
  }

  if (!response.ok) {
    throw new Error(body?.message ?? `Request failed (${response.status})`);
  }

  return body;
}
