import React from "react";

function StatusBadge({ status }) {
  let className = "badge-status ";
  if (status === "In Stock") className += "badge-in";
  else if (status === "Low Stock") className += "badge-low";
  else className += "badge-out";

  return <span className={className}>{status}</span>;
}

export default StatusBadge;
