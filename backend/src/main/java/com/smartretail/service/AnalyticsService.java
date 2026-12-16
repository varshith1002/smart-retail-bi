package com.smartretail.service;

import com.smartretail.dto.AnalyticsDTO;
import com.smartretail.dto.DashboardDTO;
import com.smartretail.model.Sale;
import com.smartretail.repository.SaleItemRepository;
import com.smartretail.repository.SaleRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AnalyticsService {

    private static final int MONTHS = 6;

    private final SaleRepository saleRepository;
    private final SaleItemRepository saleItemRepository;

    public AnalyticsService(SaleRepository saleRepository,
                            SaleItemRepository saleItemRepository) {
        this.saleRepository = saleRepository;
        this.saleItemRepository = saleItemRepository;
    }

    public AnalyticsDTO getAnalytics(Integer userId) {
        AnalyticsDTO dto = new AnalyticsDTO();
        dto.setMonthlyRevenue(getMonthlyRevenue(userId));
        dto.setBestSelling(getBestSelling(userId));
        dto.setSlowMoving(getSlowMoving(userId));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime currentStart = now.minusMonths(1);
        LocalDateTime previousStart = now.minusMonths(2);

        AnalyticsDTO.PeriodSummaryDTO current = summary("Last 30 days", saleRepository
                .findByUserIdAndSaleDateBetween(userId, currentStart, now));
        AnalyticsDTO.PeriodSummaryDTO previous = summary("Previous 30 days", saleRepository
                .findByUserIdAndSaleDateBetween(userId, previousStart, currentStart));

        current.setRevenueChangePercent(percentChange(current.getTotalRevenue(), previous.getTotalRevenue()));
        current.setSalesChangePercent(percentChange(BigDecimal.valueOf(current.getTotalSales()),
                BigDecimal.valueOf(previous.getTotalSales())));

        dto.setCurrentPeriod(current);
        dto.setPreviousPeriod(previous);
        return dto;
    }

    private List<DashboardDTO.MonthlyRevenueDTO> getMonthlyRevenue(Integer userId) {
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusMonths(MONTHS).withDayOfMonth(1)
                .withHour(0).withMinute(0).withSecond(0);

        List<DashboardDTO.MonthlyRevenueDTO> result = new ArrayList<>();
        for (Object[] row : saleRepository.findMonthlyRevenueByUserId(userId, start, end)) {
            int year = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();
            BigDecimal revenue = (BigDecimal) row[2];
            result.add(new DashboardDTO.MonthlyRevenueDTO(
                    String.format("%04d-%02d", year, month), revenue));
        }
        return result;
    }

    private List<AnalyticsDTO.ProductSalesDTO> getBestSelling(Integer userId) {
        return productSales(userId, "DESC");
    }

    private List<AnalyticsDTO.ProductSalesDTO> getSlowMoving(Integer userId) {
        return productSales(userId, "ASC");
    }

    private List<AnalyticsDTO.ProductSalesDTO> productSales(Integer userId, String order) {
        LocalDateTime start = LocalDateTime.now().minusMonths(MONTHS).withDayOfMonth(1)
                .withHour(0).withMinute(0).withSecond(0);
        LocalDateTime end = LocalDateTime.now();

        List<AnalyticsDTO.ProductSalesDTO> result = new ArrayList<>();
        for (Object[] row : saleItemRepository.findProductSalesBetween(userId, start, end)) {
            String name = (String) row[0];
            BigDecimal quantity = new BigDecimal(row[1].toString())
                    .setScale(3, RoundingMode.HALF_UP);
            BigDecimal revenue = (BigDecimal) row[2];
            result.add(new AnalyticsDTO.ProductSalesDTO(name, quantity, revenue));
        }

        // Repository already orders by quantity; reverse for slow moving.
        if ("ASC".equalsIgnoreCase(order)) {
            java.util.Collections.reverse(result);
        }

        if (result.size() > 5) {
            return new ArrayList<>(result.subList(0, 5));
        }
        return result;
    }

    private AnalyticsDTO.PeriodSummaryDTO summary(String label, List<Sale> sales) {
        BigDecimal revenue = sales.stream()
                .map(Sale::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new AnalyticsDTO.PeriodSummaryDTO(label, revenue, sales.size());
    }

    private Double percentChange(BigDecimal current, BigDecimal previous) {
        if (previous.compareTo(BigDecimal.ZERO) == 0) {
            return current.compareTo(BigDecimal.ZERO) == 0 ? 0.0 : 100.0;
        }
        return current.subtract(previous)
                .divide(previous, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(1, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
