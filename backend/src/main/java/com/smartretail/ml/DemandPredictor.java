package com.smartretail.ml;

import weka.classifiers.functions.LinearRegression;
import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instances;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Simple demand predictor using Weka Linear Regression.
 * Input: past monthly sales quantities in time order (decimal base units).
 */
public class DemandPredictor {

    private static final int SCALE = 3;

    public BigDecimal predictNext(List<BigDecimal> monthlySales) {
        if (monthlySales == null || monthlySales.isEmpty()) {
            return BigDecimal.ZERO.setScale(SCALE);
        }
        if (monthlySales.size() == 1) {
            return clean(monthlySales.get(0));
        }

        try {
            Instances data = buildDataset(monthlySales);
            LinearRegression model = new LinearRegression();
            model.buildClassifier(data);

            DenseInstance next = new DenseInstance(2);
            next.setDataset(data);
            next.setValue(0, monthlySales.size() + 1);

            double predicted = model.classifyInstance(next);
            return clean(BigDecimal.valueOf(Math.max(0, predicted)));
        } catch (Exception e) {
            return average(monthlySales);
        }
    }

    // Simple training error (average difference between actual and fitted values).
    public double trainingError(List<BigDecimal> monthlySales) {
        if (monthlySales == null || monthlySales.size() <= 1) {
            return 0;
        }

        try {
            Instances data = buildDataset(monthlySales);
            LinearRegression model = new LinearRegression();
            model.buildClassifier(data);

            double totalError = 0;
            for (int i = 0; i < data.numInstances(); i++) {
                double actual = data.instance(i).classValue();
                double fitted = model.classifyInstance(data.instance(i));
                totalError += Math.abs(actual - fitted);
            }
            return totalError / data.numInstances();
        } catch (Exception e) {
            return 0;
        }
    }

    private Instances buildDataset(List<BigDecimal> monthlySales) {
        ArrayList<Attribute> attributes = new ArrayList<>();
        attributes.add(new Attribute("month_index"));
        attributes.add(new Attribute("quantity"));

        Instances data = new Instances("demand_data", attributes, monthlySales.size());
        data.setClassIndex(1);

        for (int i = 0; i < monthlySales.size(); i++) {
            double[] values = new double[2];
            values[0] = i + 1;
            values[1] = clean(monthlySales.get(i)).doubleValue();
            data.add(new DenseInstance(1.0, values));
        }
        return data;
    }

    private BigDecimal average(List<BigDecimal> values) {
        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal value : values) {
            total = total.add(clean(value));
        }
        return clean(total.divide(BigDecimal.valueOf(values.size()), SCALE, RoundingMode.HALF_UP));
    }

    private BigDecimal clean(BigDecimal value) {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO.setScale(SCALE);
        }
        return value.setScale(SCALE, RoundingMode.HALF_UP);
    }
}
