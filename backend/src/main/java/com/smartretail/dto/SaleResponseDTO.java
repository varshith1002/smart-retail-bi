package com.smartretail.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class SaleResponseDTO {
    private Integer id;
    private LocalDateTime saleDate;
    private BigDecimal totalAmount;
    private BigDecimal returnedAmount;
    private BigDecimal netTotal;
    private List<SaleLineDTO> items;

    public SaleResponseDTO() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public LocalDateTime getSaleDate() { return saleDate; }
    public void setSaleDate(LocalDateTime saleDate) { this.saleDate = saleDate; }

    /** Original sale total; never changed by returns. */
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public BigDecimal getReturnedAmount() { return returnedAmount; }
    public void setReturnedAmount(BigDecimal returnedAmount) { this.returnedAmount = returnedAmount; }

    public BigDecimal getNetTotal() { return netTotal; }
    public void setNetTotal(BigDecimal netTotal) { this.netTotal = netTotal; }

    public List<SaleLineDTO> getItems() { return items; }
    public void setItems(List<SaleLineDTO> items) { this.items = items; }

    public static class SaleLineDTO {
        private Integer id;
        private Integer productId;
        private String productName;
        private BigDecimal quantity;             // base unit
        private BigDecimal displayQuantity;      // as entered on bill
        private String displayUnit;
        private BigDecimal unitPrice;            // price per base unit
        private BigDecimal lineTotal;            // original line total
        private BigDecimal returnedQuantity;     // base unit
        private BigDecimal returnedDisplayQuantity;
        private BigDecimal netQuantity;          // base unit
        private BigDecimal netDisplayQuantity;
        private BigDecimal returnedAmount;
        private BigDecimal netLineTotal;

        public SaleLineDTO() {}

        public Integer getId() { return id; }
        public void setId(Integer id) { this.id = id; }

        public Integer getProductId() { return productId; }
        public void setProductId(Integer productId) { this.productId = productId; }

        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }

        public BigDecimal getQuantity() { return quantity; }
        public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }

        public BigDecimal getDisplayQuantity() { return displayQuantity; }
        public void setDisplayQuantity(BigDecimal displayQuantity) { this.displayQuantity = displayQuantity; }

        public String getDisplayUnit() { return displayUnit; }
        public void setDisplayUnit(String displayUnit) { this.displayUnit = displayUnit; }

        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

        public BigDecimal getLineTotal() { return lineTotal; }
        public void setLineTotal(BigDecimal lineTotal) { this.lineTotal = lineTotal; }

        public BigDecimal getReturnedQuantity() { return returnedQuantity; }
        public void setReturnedQuantity(BigDecimal returnedQuantity) { this.returnedQuantity = returnedQuantity; }

        public BigDecimal getReturnedDisplayQuantity() { return returnedDisplayQuantity; }
        public void setReturnedDisplayQuantity(BigDecimal returnedDisplayQuantity) { this.returnedDisplayQuantity = returnedDisplayQuantity; }

        public BigDecimal getNetQuantity() { return netQuantity; }
        public void setNetQuantity(BigDecimal netQuantity) { this.netQuantity = netQuantity; }

        public BigDecimal getNetDisplayQuantity() { return netDisplayQuantity; }
        public void setNetDisplayQuantity(BigDecimal netDisplayQuantity) { this.netDisplayQuantity = netDisplayQuantity; }

        public BigDecimal getReturnedAmount() { return returnedAmount; }
        public void setReturnedAmount(BigDecimal returnedAmount) { this.returnedAmount = returnedAmount; }

        public BigDecimal getNetLineTotal() { return netLineTotal; }
        public void setNetLineTotal(BigDecimal netLineTotal) { this.netLineTotal = netLineTotal; }
    }
}
