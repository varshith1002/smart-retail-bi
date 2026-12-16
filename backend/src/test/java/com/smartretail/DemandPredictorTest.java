package com.smartretail;

import com.smartretail.ml.DemandPredictor;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DemandPredictorTest {

    @Test
    void predictsFromSalesHistory() {
        DemandPredictor predictor = new DemandPredictor();
        // Simple increasing trend: 10, 20, 30 -> next should be around 40
        BigDecimal predicted = predictor.predictNext(values(10, 20, 30));
        assertTrue(predicted.compareTo(new BigDecimal("35")) >= 0);
        assertTrue(predicted.compareTo(new BigDecimal("45")) <= 0);
    }

    @Test
    void returnsZeroWhenNoHistory() {
        DemandPredictor predictor = new DemandPredictor();
        assertEquals(0, predictor.predictNext(Collections.emptyList()).compareTo(BigDecimal.ZERO));
    }

    @Test
    void returnsValueForSingleMonth() {
        DemandPredictor predictor = new DemandPredictor();
        assertEquals(0, predictor.predictNext(Collections.singletonList(new BigDecimal("15.500")))
                .compareTo(new BigDecimal("15.500")));
    }

    @Test
    void reportsTrainingErrorForHistory() {
        DemandPredictor predictor = new DemandPredictor();
        double error = predictor.trainingError(values(10, 20, 30));
        assertTrue(error >= 0);
    }

    private List<BigDecimal> values(double... values) {
        java.util.List<BigDecimal> result = new java.util.ArrayList<>();
        for (double value : values) {
            result.add(BigDecimal.valueOf(value));
        }
        return result;
    }
}
