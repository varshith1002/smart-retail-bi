package com.smartretail.dto;

import java.math.BigDecimal;

public class ReturnRequestDTO {
    private Integer saleItemId;
    private BigDecimal quantity;

    public ReturnRequestDTO() {}

    public Integer getSaleItemId() { return saleItemId; }
    public void setSaleItemId(Integer saleItemId) { this.saleItemId = saleItemId; }

    /** Returned quantity in the same unit shown on the original bill line. */
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
}
