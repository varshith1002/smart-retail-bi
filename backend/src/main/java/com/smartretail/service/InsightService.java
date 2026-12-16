package com.smartretail.service;

import com.smartretail.dto.InsightDTO;
import com.smartretail.ml.DemandPredictor;
import com.smartretail.model.Product;
import com.smartretail.repository.ProductRepository;
import com.smartretail.repository.SaleItemRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class InsightService {

    private static final String MODEL_NAME = "Weka Linear Regression";

    private final ProductRepository productRepository;
    private final SaleItemRepository saleItemRepository;
    private final DemandPredictor demandPredictor = new DemandPredictor();

    public InsightService(ProductRepository productRepository, SaleItemRepository saleItemRepository) {
        this.productRepository = productRepository;
        this.saleItemRepository = saleItemRepository;
    }

    public List<InsightDTO> getInsights(Integer userId) {
        List<Product> products = productRepository.findAllByUserId(userId);
        Map<Integer, List<BigDecimal>> salesHistory = buildSalesHistory(userId);

        List<InsightDTO> insights = new ArrayList<>();
        for (Product product : products) {
            List<BigDecimal> history = salesHistory.getOrDefault(product.getId(), new ArrayList<>());
            BigDecimal predictedDemand = demandPredictor.predictNext(history);
            BigDecimal currentStock = product.getStockQuantity() == null
                    ? BigDecimal.ZERO
                    : product.getStockQuantity().setScale(3, RoundingMode.HALF_UP);
            BigDecimal suggestedRestock = predictedDemand.subtract(currentStock).max(BigDecimal.ZERO);

            InsightDTO dto = new InsightDTO();
            dto.setProductId(product.getId());
            dto.setProductName(product.getName());
            dto.setCurrentStock(currentStock);
            dto.setPredictedDemand(predictedDemand);
            dto.setSuggestedRestock(suggestedRestock);
            dto.setRiskLevel(calculateRisk(currentStock, predictedDemand));
            dto.setExplanation(buildExplanation(product.getName(), currentStock, predictedDemand,
                    suggestedRestock, history.size()));
            dto.setModelName(MODEL_NAME);
            dto.setHistoryMonths(history.size());
            dto.setTrainingError(round(demandPredictor.trainingError(history)));
            insights.add(dto);
        }

        // Show highest risk first (simple sort)
        insights.sort((a, b) -> riskOrder(b.getRiskLevel()) - riskOrder(a.getRiskLevel()));
        return insights;
    }

    // Build monthly sales history per product (in time order)
    private Map<Integer, List<BigDecimal>> buildSalesHistory(Integer userId) {
        List<Object[]> rows = saleItemRepository.findMonthlyProductSales(userId);
        Map<Integer, List<BigDecimal>> map = new HashMap<>();

        for (Object[] row : rows) {
            // row: year, month, productId, productName, totalQty
            Integer productId = ((Number) row[2]).intValue();
            BigDecimal qty = new BigDecimal(row[4].toString())
                    .setScale(3, RoundingMode.HALF_UP).max(BigDecimal.ZERO);
            map.computeIfAbsent(productId, k -> new ArrayList<>()).add(qty);
        }
        return map;
    }

    private String calculateRisk(BigDecimal currentStock, BigDecimal predictedDemand) {
        if (currentStock.compareTo(BigDecimal.ZERO) == 0 && predictedDemand.compareTo(BigDecimal.ZERO) > 0) {
            return "High";
        }
        if (currentStock.compareTo(predictedDemand) < 0) {
            BigDecimal gap = predictedDemand.subtract(currentStock);
            return gap.compareTo(BigDecimal.TEN) >= 0 ? "High" : "Medium";
        }
        return "Low";
    }

    private int riskOrder(String risk) {
        if ("High".equalsIgnoreCase(risk)) return 3;
        if ("Medium".equalsIgnoreCase(risk)) return 2;
        return 1;
    }

    private String buildExplanation(String name, BigDecimal stock, BigDecimal predicted,
                                    BigDecimal restock, int historyMonths) {
        String base = "Predicted demand: " + text(predicted) + " units. Current stock: " + text(stock) + " units.";
        if (historyMonths == 0) {
            base = base + " No sales history yet, so prediction is based on available data.";
        } else {
            base = base + " Based on " + historyMonths + " month(s) of sales history.";
        }

        if (restock.compareTo(BigDecimal.ZERO) > 0) {
            return base + " Suggested restock for " + name + ": " + text(restock) + " units.";
        }
        return base + " Stock is enough for " + name + ". No restock needed now.";
    }

    private String text(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
