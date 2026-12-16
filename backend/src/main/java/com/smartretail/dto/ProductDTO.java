package com.smartretail.dto;

import java.math.BigDecimal;

// Used for both request and response (simple)
public class ProductDTO {
    private Integer id;
    private String name;
    private String category;
    private String unitType;
    private BigDecimal price;
    private BigDecimal stockQuantity;
    private String stockStatus; // In Stock / Low Stock / Out of Stock

    public ProductDTO() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getUnitType() { return unitType; }
    public void setUnitType(String unitType) { this.unitType = unitType; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public BigDecimal getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(BigDecimal stockQuantity) { this.stockQuantity = stockQuantity; }

    public String getStockStatus() { return stockStatus; }
    public void setStockStatus(String stockStatus) { this.stockStatus = stockStatus; }
}
