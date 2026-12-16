package com.smartretail;

import com.smartretail.dto.InsightDTO;
import com.smartretail.model.Product;
import com.smartretail.repository.ProductRepository;
import com.smartretail.repository.SaleItemRepository;
import com.smartretail.service.InsightService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InsightServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private SaleItemRepository saleItemRepository;

    @InjectMocks
    private InsightService insightService;

    @Test
    void buildsRestockInsightWithModelDetailsForUser() {
        Product product = product(4, "Mouse", "0");
        when(productRepository.findAllByUserId(7)).thenReturn(List.of(product));
        when(saleItemRepository.findMonthlyProductSales(7)).thenReturn(List.of(
                new Object[]{2026, 10, 4, "Mouse", 5},
                new Object[]{2026, 11, 4, "Mouse", 10},
                new Object[]{2026, 12, 4, "Mouse", 15}
        ));

        List<InsightDTO> insights = insightService.getInsights(7);

        assertEquals(1, insights.size());
        InsightDTO insight = insights.get(0);
        assertEquals(4, insight.getProductId());
        assertTrue(insight.getPredictedDemand().compareTo(BigDecimal.ZERO) > 0);
        assertEquals(0, insight.getPredictedDemand().compareTo(insight.getSuggestedRestock()));
        assertEquals("High", insight.getRiskLevel());
        assertEquals("Weka Linear Regression", insight.getModelName());
        assertEquals(3, insight.getHistoryMonths());
        assertTrue(insight.getTrainingError() >= 0);
        verify(saleItemRepository).findMonthlyProductSales(7);
    }

    @Test
    void handlesDecimalSalesHistory() {
        Product product = product(6, "Rice", "1.250");
        when(productRepository.findAllByUserId(7)).thenReturn(List.of(product));
        when(saleItemRepository.findMonthlyProductSales(7)).thenReturn(List.of(
                new Object[]{2026, 11, 6, "Rice", new BigDecimal("2.500")},
                new Object[]{2026, 12, 6, "Rice", new BigDecimal("3.750")}
        ));

        InsightDTO insight = insightService.getInsights(7).get(0);

        assertTrue(insight.getPredictedDemand().compareTo(BigDecimal.ZERO) > 0);
        assertEquals(2, insight.getHistoryMonths());
        assertTrue(insight.getExplanation().contains("Current stock: 1.25 units"));
    }

    @Test
    void returnsEmptyListWhenUserHasNoProducts() {
        when(productRepository.findAllByUserId(7)).thenReturn(List.of());

        assertTrue(insightService.getInsights(7).isEmpty());
    }

    private Product product(int id, String name, String stock) {
        Product product = new Product();
        product.setId(id);
        product.setUserId(7);
        product.setName(name);
        product.setCategory("Grocery");
        product.setUnitType("KG");
        product.setPrice(new BigDecimal("50"));
        product.setStockQuantity(new BigDecimal(stock));
        return product;
    }
}
