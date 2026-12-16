package com.smartretail.dto;

import java.math.BigDecimal;
import java.util.List;

public class SaleRequestDTO {
    private List<SaleItemRequest> items;

    public SaleRequestDTO() {}

    public List<SaleItemRequest> getItems() { return items; }
    public void setItems(List<SaleItemRequest> items) { this.items = items; }

    // Inner class keeps it simple (one file)
    public static class SaleItemRequest {
        private Integer productId;
        private BigDecimal quantity;
        private String unit;

        public SaleItemRequest() {}

        public Integer getProductId() { return productId; }
        public void setProductId(Integer productId) { this.productId = productId; }

        /** Quantity as shown to the user, e.g. 750 for G. */
        public BigDecimal getQuantity() { return quantity; }
        public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }

        /** UNIT, KG, G, LITRE or ML. Blank uses the product's base unit. */
        public String getUnit() { return unit; }
        public void setUnit(String unit) { this.unit = unit; }
    }
}
