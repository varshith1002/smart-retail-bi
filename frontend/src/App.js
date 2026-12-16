import React, { useEffect, useState } from "react";
import Sidebar from "./components/Sidebar";
import ProfileMenu from "./components/ProfileMenu";
import Dashboard from "./pages/Dashboard";
import Products from "./pages/Products";
import Sales from "./pages/Sales";
import Analytics from "./pages/Analytics";
import Insights from "./pages/Insights";
import Login from "./pages/Login";
import Signup from "./pages/Signup";
import { getMe, logout } from "./services/authService";

function App() {
  const [activePage, setActivePage] = useState("dashboard");
  const [profile, setProfile] = useState(null);
  const [authLoading, setAuthLoading] = useState(true);
  const [authMode, setAuthMode] = useState("login");

  useEffect(() => {
    checkSession();
  }, []);

  const checkSession = async () => {
    try {
      setProfile(await getMe());
    } catch {
      setProfile(null);
    } finally {
      setAuthLoading(false);
    }
  };

  const handleLogin = (userProfile) => {
    setProfile(userProfile);
    setActivePage("dashboard");
  };

  const handleLogout = async () => {
    try {
      await logout();
    } catch {
      // Clear locally even if the server call fails.
    } finally {
      setProfile(null);
      setActivePage("dashboard");
    }
  };

  // Simple page switching (no extra router library)
  const renderPage = () => {
    switch (activePage) {
      case "products":
        return <Products />;
      case "sales":
        return <Sales goTo={setActivePage} shop={profile} />;
      case "analytics":
        return <Analytics />;
      case "insights":
        return <Insights />;
      default:
        return <Dashboard goTo={setActivePage} />;
    }
  };

  if (authLoading) {
    return (
      <div className="app-loading">
        <div className="auth-logo">SR</div>
        <p className="small-muted">Preparing your workspace...</p>
      </div>
    );
  }

  if (!profile) {
    return authMode === "login" ? (
      <Login onLogin={handleLogin} onSwitch={() => setAuthMode("signup")} />
    ) : (
      <Signup onSignup={handleLogin} onSwitch={() => setAuthMode("login")} />
    );
  }

  return (
    <div className="app-layout">
      <Sidebar activePage={activePage} onChange={setActivePage} />
      <main className="main-content">
        <div className="content-topbar">
          <div>
            <span className="workspace-kicker">WORKSPACE</span>
            <strong className="workspace-name">{profile.shopName}</strong>
          </div>
          <ProfileMenu profile={profile} onLogout={handleLogout} />
        </div>
        {renderPage()}
      </main>
    </div>
  );
}

export default App;
