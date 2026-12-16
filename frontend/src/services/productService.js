import { apiRequest } from "./api";

export function getProducts(filters = {}) {
  const params = new URLSearchParams();
  if (filters.name) params.append("name", filters.name);
  if (filters.category) params.append("category", filters.category);
  if (filters.stockStatus) params.append("stockStatus", filters.stockStatus);
  const query = params.toString() ? `?${params.toString()}` : "";
  return apiRequest(`/products${query}`);
}

export function createProduct(product) {
  return apiRequest("/products", { method: "POST", body: JSON.stringify(product) });
}

export function updateProduct(id, product) {
  return apiRequest(`/products/${id}`, { method: "PUT", body: JSON.stringify(product) });
}

export function deleteProduct(id) {
  return apiRequest(`/products/${id}`, { method: "DELETE" });
}
