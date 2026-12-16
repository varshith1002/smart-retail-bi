package com.smartretail.dto;

import java.math.BigDecimal;
import java.util.List;

public class AnalyticsDTO {
    private List<DashboardDTO.MonthlyRevenueDTO> monthlyRevenue;
    private List<ProductSalesDTO> bestSelling;
    private List<ProductSalesDTO> slowMoving;
    private PeriodSummaryDTO currentPeriod;
    private PeriodSummaryDTO previousPeriod;

    public AnalyticsDTO() {}

    public List<DashboardDTO.MonthlyRevenueDTO> getMonthlyRevenue() { return monthlyRevenue; }
    public void setMonthlyRevenue(List<DashboardDTO.MonthlyRevenueDTO> monthlyRevenue) { this.monthlyRevenue = monthlyRevenue; }

    public List<ProductSalesDTO> getBestSelling() { return bestSelling; }
    public void setBestSelling(List<ProductSalesDTO> bestSelling) { this.bestSelling = bestSelling; }

    public List<ProductSalesDTO> getSlowMoving() { return slowMoving; }
    public void setSlowMoving(List<ProductSalesDTO> slowMoving) { this.slowMoving = slowMoving; }

    public PeriodSummaryDTO getCurrentPeriod() { return currentPeriod; }
    public void setCurrentPeriod(PeriodSummaryDTO currentPeriod) { this.currentPeriod = currentPeriod; }

    public PeriodSummaryDTO getPreviousPeriod() { return previousPeriod; }
    public void setPreviousPeriod(PeriodSummaryDTO previousPeriod) { this.previousPeriod = previousPeriod; }

    public static class ProductSalesDTO {
        private String productName;
        private BigDecimal quantitySold;
        private BigDecimal revenue;

        public ProductSalesDTO() {}
        public ProductSalesDTO(String productName, BigDecimal quantitySold, BigDecimal revenue) {
            this.productName = productName;
            this.quantitySold = quantitySold;
            this.revenue = revenue;
        }

        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        public BigDecimal getQuantitySold() { return quantitySold; }
        public void setQuantitySold(BigDecimal quantitySold) { this.quantitySold = quantitySold; }
        public BigDecimal getRevenue() { return revenue; }
        public void setRevenue(BigDecimal revenue) { this.revenue = revenue; }
    }

    public static class PeriodSummaryDTO {
        private String label;
        private BigDecimal totalRevenue;
        private long totalSales;
        private Double revenueChangePercent;
        private Double salesChangePercent;

        public PeriodSummaryDTO() {}
        public PeriodSummaryDTO(String label, BigDecimal totalRevenue, long totalSales) {
            this.label = label;
            this.totalRevenue = totalRevenue;
            this.totalSales = totalSales;
        }

        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }

        public BigDecimal getTotalRevenue() { return totalRevenue; }
        public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }

        public long getTotalSales() { return totalSales; }
        public void setTotalSales(long totalSales) { this.totalSales = totalSales; }

        public Double getRevenueChangePercent() { return revenueChangePercent; }
        public void setRevenueChangePercent(Double revenueChangePercent) { this.revenueChangePercent = revenueChangePercent; }

        public Double getSalesChangePercent() { return salesChangePercent; }
        public void setSalesChangePercent(Double salesChangePercent) { this.salesChangePercent = salesChangePercent; }
    }
}
