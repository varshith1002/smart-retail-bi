import React, { useState } from "react";
import { login } from "../services/authService";

function Login({ onLogin, onSwitch }) {
  const [form, setForm] = useState({ email: "", password: "" });
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");

    if (!form.email || !form.password) {
      setError("Please enter email and password.");
      return;
    }

    try {
      setBusy(true);
      const profile = await login(form);
      onLogin(profile);
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="auth-screen">
      <section className="auth-brand">
        <div className="auth-logo">SR</div>
        <h1>Smart Retail</h1>
        <p className="auth-tagline">A simple workspace to manage stock, record sales, and see what to restock next.</p>
        <div className="auth-features">
          <span>Private workspace</span>
          <span>Sales analytics</span>
          <span>Smart restock insights</span>
        </div>
      </section>

      <section className="auth-panel">
        <form className="auth-card" onSubmit={handleSubmit}>
          <div className="auth-kicker">WELCOME BACK</div>
          <h2>Sign in to your store</h2>
          <p className="small-muted">Your products, sales and insights stay private to your account.</p>

          {error && <div className="message-error">{error}</div>}

          <div className="mb-3">
            <label className="form-label">Email</label>
            <input
              className="form-control"
              type="email"
              name="email"
              value={form.email}
              onChange={handleChange}
              placeholder="you@shop.com"
              autoComplete="email"
            />
          </div>

          <div className="mb-3">
            <label className="form-label">Password</label>
            <input
              className="form-control"
              type="password"
              name="password"
              value={form.password}
              onChange={handleChange}
              placeholder="Enter password"
              autoComplete="current-password"
            />
          </div>

          <button className="btn btn-primary w-100 auth-submit" disabled={busy}>
            {busy ? "Signing in..." : "Sign In"}
          </button>

          <p className="auth-switch">
            New here?{" "}
            <button type="button" className="link-btn" onClick={onSwitch}>
              Create an account
            </button>
          </p>
        </form>
      </section>
    </div>
  );
}

export default Login;
