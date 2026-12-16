import { apiRequest } from "./api";

export function getAnalytics() {
  return apiRequest("/analytics");
}
