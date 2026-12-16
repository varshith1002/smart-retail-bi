package com.smartretail.service;

import com.smartretail.dto.DashboardDTO;
import com.smartretail.dto.ProductDTO;
import com.smartretail.model.Product;
import com.smartretail.model.Sale;
import com.smartretail.repository.ProductRepository;
import com.smartretail.repository.SaleRepository;
import com.smartretail.util.UnitConverter;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class DashboardService {

    private static final BigDecimal LOW_STOCK_THRESHOLD = BigDecimal.valueOf(5);

    private final ProductRepository productRepository;
    private final SaleRepository saleRepository;
    private final SalesService salesService;

    public DashboardService(ProductRepository productRepository,
                            SaleRepository saleRepository,
                            SalesService salesService) {
        this.productRepository = productRepository;
        this.saleRepository = saleRepository;
        this.salesService = salesService;
    }

    public DashboardDTO getDashboard(Integer userId) {
        DashboardDTO dto = new DashboardDTO();

        List<Sale> sales = saleRepository.findByUserId(userId);
        BigDecimal totalRevenue = sales.stream()
                .map(Sale::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        dto.setTotalRevenue(totalRevenue);
        dto.setTotalSales(sales.size());

        List<Product> products = productRepository.findAllByUserId(userId);
        dto.setTotalProducts(products.size());

        List<ProductDTO> lowStock = products.stream()
                .filter(p -> p.getStockQuantity() != null
                        && p.getStockQuantity().compareTo(LOW_STOCK_THRESHOLD) <= 0)
                .map(p -> {
                    ProductDTO pd = new ProductDTO();
                    pd.setId(p.getId());
                    pd.setName(p.getName());
                    pd.setCategory(p.getCategory());
                    pd.setUnitType(p.getUnitType() == null ? UnitConverter.UNIT : p.getUnitType());
                    pd.setPrice(p.getPrice());
                    pd.setStockQuantity(p.getStockQuantity());
                    pd.setStockStatus(p.getStockQuantity().compareTo(BigDecimal.ZERO) <= 0
                            ? "Out of Stock" : "Low Stock");
                    return pd;
                })
                .toList();

        dto.setLowStockCount(lowStock.size());
        dto.setLowStockProducts(lowStock);
        dto.setRecentSales(salesService.getRecentSales(userId));

        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusMonths(6).withDayOfMonth(1)
                .withHour(0).withMinute(0).withSecond(0);
        List<Object[]> rows = saleRepository.findMonthlyRevenueByUserId(userId, start, end);

        List<DashboardDTO.MonthlyRevenueDTO> monthly = new ArrayList<>();
        for (Object[] row : rows) {
            int year = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();
            BigDecimal revenue = (BigDecimal) row[2];
            monthly.add(new DashboardDTO.MonthlyRevenueDTO(
                    String.format("%04d-%02d", year, month), revenue));
        }
        dto.setMonthlyRevenue(monthly);

        return dto;
    }
}
