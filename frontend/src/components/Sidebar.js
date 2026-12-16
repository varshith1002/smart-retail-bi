import React from "react";

const menuItems = [
  { key: "dashboard", label: "Dashboard", mark: "▦" },
  { key: "products", label: "Products", mark: "▣" },
  { key: "sales", label: "Sales", mark: "↗" },
  { key: "analytics", label: "Analytics", mark: "◎" },
  { key: "insights", label: "Smart Insights", mark: "✦" },
];

function Sidebar({ activePage, onChange }) {
  return (
    <aside className="sidebar">
      <div className="brand">
        <div className="brand-tile">SR</div>
        <div>
          Smart Retail
          <small>Business Intelligence</small>
        </div>
      </div>

      <nav className="nav-list">
        {menuItems.map((item) => (
          <button
            key={item.key}
            className={`nav-btn ${activePage === item.key ? "active" : ""}`}
            onClick={() => onChange(item.key)}
          >
            <span className="nav-mark">{item.mark}</span>
            {item.label}
          </button>
        ))}
      </nav>

      <div className="sidebar-foot">
        <span className="session-dot"></span>
        Private session
      </div>
    </aside>
  );
}

export default Sidebar;
