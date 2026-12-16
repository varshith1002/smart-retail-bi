import { apiRequest } from "./api";

export function createSale(sale) {
  return apiRequest("/sales", { method: "POST", body: JSON.stringify(sale) });
}

export function getSales() {
  return apiRequest("/sales");
}

export function returnSaleItem(saleItemId, quantity) {
  return apiRequest("/sales/return", {
    method: "POST",
    body: JSON.stringify({ saleItemId, quantity }),
  });
}
