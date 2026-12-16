import React from "react";

function StatCard({ label, value, hint, tone = "default" }) {
  return (
    <div className={`card-box stat-card stat-${tone} h-100`}>
      <div className="label">{label}</div>
      <div className="value">{value}</div>
      {hint && <div className="stat-hint">{hint}</div>}
    </div>
  );
}

export default StatCard;
