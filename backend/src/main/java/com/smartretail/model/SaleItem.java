package com.smartretail.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "sale_items")
public class SaleItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "sale_id", nullable = false)
    private Sale sale;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /** Quantity in the product's base unit (piece, kg or litre). */
    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal quantity;

    /** Quantity exactly as entered on the bill, e.g. 750 grams. */
    @Column(name = "display_quantity", nullable = false, precision = 10, scale = 3)
    private BigDecimal displayQuantity;

    @Column(name = "display_unit", nullable = false, length = 10)
    private String displayUnit;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "line_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal lineTotal;

    /** Returned quantity in the base unit. Original sale is never changed. */
    @Column(name = "returned_quantity", nullable = false, precision = 10, scale = 3)
    private BigDecimal returnedQuantity = BigDecimal.ZERO;

    public SaleItem() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Sale getSale() { return sale; }
    public void setSale(Sale sale) { this.sale = sale; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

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
}
