import { useEffect, useState } from "react";
import { api } from "./api";
import Dashboard from "./Dashboard";

export default function App() {
  const [mode, setMode] = useState("login");
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [session, setSession] = useState(() => {
    const stored = localStorage.getItem("reading-tracker-session");
    return stored ? JSON.parse(stored) : null;
  });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    function onUnauthorized() {
      setSession(null);
      setError("Your session expired. Please sign in again.");
    }

    window.addEventListener("reading-tracker-unauthorized", onUnauthorized);
    return () => window.removeEventListener("reading-tracker-unauthorized", onUnauthorized);
  }, []);

  async function submit(event) {
    event.preventDefault();
    setError("");
    setLoading(true);

    try {
      const result = await api(`/api/auth/${mode === "login" ? "login" : "register"}`, {
        method: "POST",
        body: JSON.stringify(
          mode === "login" ? { email, password } : { name, email, password }
        ),
      });
      localStorage.setItem("reading-tracker-session", JSON.stringify(result));
      setSession(result);
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setLoading(false);
    }
  }

  if (session) {
    return (
      <Dashboard
        session={session}
        onLogout={() => {
          localStorage.removeItem("reading-tracker-session");
          setSession(null);
        }}
      />
    );
  }

  return (
    <main className="auth-layout">
      <section className="intro-panel">
        <a className="brand" href="/">Leafline</a>
        <div className="intro-copy">
          <p className="eyebrow">A LITTLE SPACE FOR BIG STORIES</p>
          <h1>Keep your next chapter close.</h1>
          <p>Track your books, celebrate your progress, and find your reading rhythm.</p>
        </div>
        <div className="book-stack" aria-hidden="true">
          <span>READ</span><span>GROW</span><span>AGAIN</span>
        </div>
      </section>

      <section className="form-panel">
        <div className="form-card">
          <p className="eyebrow">{mode === "login" ? "WELCOME BACK" : "START YOUR LIBRARY"}</p>
          <h2>{mode === "login" ? "Sign in" : "Create your account"}</h2>
          <p className="muted">Your reading journey, all in one place.</p>

          <div className="mode-switch">
            <button className={mode === "login" ? "active" : ""} onClick={() => setMode("login")}>Sign in</button>
            <button className={mode === "register" ? "active" : ""} onClick={() => setMode("register")}>Create account</button>
          </div>

          <form onSubmit={submit}>
            {mode === "register" && (
              <label>
                Your name
                <input value={name} onChange={(event) => setName(event.target.value)} required maxLength={100} autoComplete="name" />
              </label>
            )}
            <label>
              Email
              <input type="email" value={email} onChange={(event) => setEmail(event.target.value)} required maxLength={255} autoComplete="email" />
            </label>
            <label>
              Password
              <input type="password" value={password} onChange={(event) => setPassword(event.target.value)} required minLength={mode === "register" ? 8 : undefined} autoComplete={mode === "login" ? "current-password" : "new-password"} />
            </label>
            {error && <p className="error-message" role="alert">{error}</p>}
            <button className="primary-button" disabled={loading}>
              {loading ? "Please wait…" : mode === "login" ? "Sign in" : "Create account"}
            </button>
          </form>
          <p className="fine-print">A calm place to keep track of the stories you love.</p>
        </div>
      </section>
    </main>
  );
}
