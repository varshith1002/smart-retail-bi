import React, { useState } from "react";
import { signup, login } from "../services/authService";

const emptyForm = {
  name: "",
  email: "",
  password: "",
  phone: "",
  shopName: "",
  address: "",
};

function Signup({ onSignup, onSwitch }) {
  const [form, setForm] = useState(emptyForm);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");

    for (const field of Object.keys(emptyForm)) {
      if (!form[field]) {
        setError("Please fill all fields.");
        return;
      }
    }

    try {
      setBusy(true);
      await signup(form);
      // Auto sign-in so the user lands straight in the empty workspace.
      const profile = await login({ email: form.email, password: form.password });
      onSignup(profile);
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
        <h1>Start your workspace</h1>
        <p className="auth-tagline">Set up your shop once. Then add products and record sales at your own pace.</p>
        <div className="auth-features">
          <span>Name & contact</span>
          <span>Shop details</span>
          <span>Empty clean start</span>
        </div>
      </section>

      <section className="auth-panel">
        <form className="auth-card auth-card-wide" onSubmit={handleSubmit}>
          <div className="auth-kicker">CREATE ACCOUNT</div>
          <h2>Set up your store</h2>
          <p className="small-muted">These details are shown in your profile popup.</p>

          {error && <div className="message-error">{error}</div>}

          <div className="row g-3">
            <div className="col-md-6">
              <label className="form-label">Your Name</label>
              <input className="form-control" name="name" value={form.name} onChange={handleChange} />
            </div>
            <div className="col-md-6">
              <label className="form-label">Email</label>
              <input className="form-control" type="email" name="email" value={form.email} onChange={handleChange} />
            </div>
            <div className="col-md-6">
              <label className="form-label">Password</label>
              <input className="form-control" type="password" name="password" value={form.password} onChange={handleChange} />
            </div>
            <div className="col-md-6">
              <label className="form-label">Phone</label>
              <input className="form-control" name="phone" value={form.phone} onChange={handleChange} />
            </div>
            <div className="col-md-6">
              <label className="form-label">Shop Name</label>
              <input className="form-control" name="shopName" value={form.shopName} onChange={handleChange} />
            </div>
            <div className="col-md-6">
              <label className="form-label">Address</label>
              <input className="form-control" name="address" value={form.address} onChange={handleChange} />
            </div>
          </div>

          <button className="btn btn-primary w-100 auth-submit mt-4" disabled={busy}>
            {busy ? "Creating..." : "Create Account"}
          </button>

          <p className="auth-switch">
            Already have an account?{" "}
            <button type="button" className="link-btn" onClick={onSwitch}>
              Sign in
            </button>
          </p>
        </form>
      </section>
    </div>
  );
}

export default Signup;
