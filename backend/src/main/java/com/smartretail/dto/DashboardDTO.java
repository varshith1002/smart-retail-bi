package com.smartretail.dto;

import java.math.BigDecimal;
import java.util.List;

public class DashboardDTO {
    private BigDecimal totalRevenue;
    private long totalSales;
    private long totalProducts;
    private long lowStockCount;
    private List<SaleResponseDTO> recentSales;
    private List<ProductDTO> lowStockProducts;
    private List<MonthlyRevenueDTO> monthlyRevenue;

    public DashboardDTO() {}

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }

    public long getTotalSales() { return totalSales; }
    public void setTotalSales(long totalSales) { this.totalSales = totalSales; }

    public long getTotalProducts() { return totalProducts; }
    public void setTotalProducts(long totalProducts) { this.totalProducts = totalProducts; }

    public long getLowStockCount() { return lowStockCount; }
    public void setLowStockCount(long lowStockCount) { this.lowStockCount = lowStockCount; }

    public List<SaleResponseDTO> getRecentSales() { return recentSales; }
    public void setRecentSales(List<SaleResponseDTO> recentSales) { this.recentSales = recentSales; }

    public List<ProductDTO> getLowStockProducts() { return lowStockProducts; }
    public void setLowStockProducts(List<ProductDTO> lowStockProducts) { this.lowStockProducts = lowStockProducts; }

    public List<MonthlyRevenueDTO> getMonthlyRevenue() { return monthlyRevenue; }
    public void setMonthlyRevenue(List<MonthlyRevenueDTO> monthlyRevenue) { this.monthlyRevenue = monthlyRevenue; }

    public static class MonthlyRevenueDTO {
        private String month; // e.g. 2026-12
        private BigDecimal revenue;

        public MonthlyRevenueDTO() {}
        public MonthlyRevenueDTO(String month, BigDecimal revenue) {
            this.month = month;
            this.revenue = revenue;
        }

        public String getMonth() { return month; }
        public void setMonth(String month) { this.month = month; }

        public BigDecimal getRevenue() { return revenue; }
        public void setRevenue(BigDecimal revenue) { this.revenue = revenue; }
    }
}
