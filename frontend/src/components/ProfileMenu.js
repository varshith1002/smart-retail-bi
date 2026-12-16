import React, { useState } from "react";

function ProfileMenu({ profile, onLogout }) {
  const [open, setOpen] = useState(false);

  const initials = (profile.name || "U")
    .trim()
    .split(/\s+/)
    .map((part) => part[0])
    .slice(0, 2)
    .join("")
    .toUpperCase();

  return (
    <div className="profile-menu">
      <button className="profile-trigger" onClick={() => setOpen(!open)}>
        <span className="profile-avatar">{initials}</span>
        <span className="profile-name">{profile.name}</span>
        <span className="profile-caret">▾</span>
      </button>

      {open && (
        <div className="profile-popover">
          <div className="profile-popover-head">
            <span className="profile-avatar large">{initials}</span>
            <div>
              <strong>{profile.name}</strong>
              <div className="small-muted">{profile.shopName}</div>
            </div>
          </div>
          <div className="profile-detail">
            <span>Phone</span>
            <strong>{profile.phone}</strong>
          </div>
          <div className="profile-detail">
            <span>Shop</span>
            <strong>{profile.shopName}</strong>
          </div>
          <div className="profile-detail">
            <span>Address</span>
            <strong>{profile.address}</strong>
          </div>
          <button className="btn btn-outline-danger w-100 mt-3" onClick={onLogout}>
            Logout
          </button>
        </div>
      )}
    </div>
  );
}

export default ProfileMenu;
