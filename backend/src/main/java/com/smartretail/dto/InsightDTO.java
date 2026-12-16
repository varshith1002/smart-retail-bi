package com.smartretail.dto;

import java.math.BigDecimal;

public class InsightDTO {
    private Integer productId;
    private String productName;
    private BigDecimal currentStock;
    private BigDecimal predictedDemand;
    private BigDecimal suggestedRestock;
    private String riskLevel;
    private String explanation;
    private String modelName;
    private int historyMonths;
    private double trainingError;

    public InsightDTO() {}

    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public BigDecimal getCurrentStock() { return currentStock; }
    public void setCurrentStock(BigDecimal currentStock) { this.currentStock = currentStock; }

    public BigDecimal getPredictedDemand() { return predictedDemand; }
    public void setPredictedDemand(BigDecimal predictedDemand) { this.predictedDemand = predictedDemand; }

    public BigDecimal getSuggestedRestock() { return suggestedRestock; }
    public void setSuggestedRestock(BigDecimal suggestedRestock) { this.suggestedRestock = suggestedRestock; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String risk) { this.riskLevel = risk; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }

    public int getHistoryMonths() { return historyMonths; }
    public void setHistoryMonths(int historyMonths) { this.historyMonths = historyMonths; }

    public double getTrainingError() { return trainingError; }
    public void setTrainingError(double trainingError) { this.trainingError = trainingError; }
}
