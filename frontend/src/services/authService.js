import { apiRequest } from "./api";

export function signup(data) {
  return apiRequest("/auth/signup", {
    method: "POST",
    body: JSON.stringify(data),
  });
}

export function login(data) {
  return apiRequest("/auth/login", {
    method: "POST",
    body: JSON.stringify(data),
  });
}

export function logout() {
  return apiRequest("/auth/logout", { method: "POST" });
}

export function getMe() {
  return apiRequest("/auth/me");
}
