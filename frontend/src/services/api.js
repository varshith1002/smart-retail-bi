const BASE_URL = "http://localhost:8080/api";

// Simple helper for API calls (uses built-in fetch)
export async function apiRequest(path, options = {}) {
  const response = await fetch(BASE_URL + path, {
    credentials: "include", // sends the login session cookie
    headers: { "Content-Type": "application/json" },
    ...options,
  });

  const data = await response.json().catch(() => ({}));

  if (!response.ok) {
    // Backend sends { message: "..." }
    throw new Error(data.message || "Request failed.");
  }

  return data;
}
