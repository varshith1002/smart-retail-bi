import React from "react";

function TopBar({ title, subtitle, actionLabel, onAction }) {
  const today = new Date().toLocaleDateString("en-IN", {
    weekday: "short",
    day: "numeric",
    month: "short",
  });

  return (
    <div className="topbar">
      <div>
        <span className="page-kicker">WORKSPACE / {title.toUpperCase()}</span>
        <h1 className="page-title">{title}</h1>
        {subtitle && <p className="page-subtitle">{subtitle}</p>}
      </div>
      <div className="d-flex align-items-center gap-3">
        <span className="date-chip">{today}</span>
        {actionLabel && (
          <button className="btn btn-primary" onClick={onAction}>
            {actionLabel}
          </button>
        )}
      </div>
    </div>
  );
}

export default TopBar;
