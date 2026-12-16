package com.smartretail.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;

/**
 * Small grocery unit helper.
 * Products are priced per base unit: UNIT, KG or LITRE.
 * Bills may be entered in G or ML and are converted back to the base unit.
 */
public class UnitConverter {

    public static final String UNIT = "UNIT";
    public static final String KG = "KG";
    public static final String LITRE = "LITRE";
    public static final String G = "G";
    public static final String ML = "ML";

    private static final Set<String> BASE_UNITS = Set.of(UNIT, KG, LITRE);
    private static final BigDecimal THOUSAND = BigDecimal.valueOf(1000);
    private static final int SCALE = 3;

    public String normalizeBaseUnit(String unitType) {
        if (unitType == null || unitType.trim().isEmpty()) {
            return UNIT;
        }
        String normalized = unitType.trim().toUpperCase();
        if (!BASE_UNITS.contains(normalized)) {
            throw new IllegalArgumentException("Unsupported product unit: " + unitType);
        }
        return normalized;
    }

    public String resolveDisplayUnit(String requestedUnit, String productBaseUnit) {
        String base = normalizeBaseUnit(productBaseUnit);
        if (requestedUnit == null || requestedUnit.trim().isEmpty()) {
            return base;
        }
        String unit = requestedUnit.trim().toUpperCase();

        if (unit.equals(base)) {
            return unit;
        }
        if ((KG.equals(base) && G.equals(unit)) || (LITRE.equals(base) && ML.equals(unit))) {
            return unit;
        }
        throw new IllegalArgumentException("Unit " + unit + " is not valid for a product priced per " + base + ".");
    }

    /** Converts the quantity the user entered into the product's base unit. */
    public BigDecimal toBase(BigDecimal displayQuantity, String displayUnit) {
        if (displayQuantity == null || displayQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0.");
        }
        String unit = displayUnit == null ? UNIT : displayUnit.trim().toUpperCase();

        BigDecimal base = switch (unit) {
            case G -> displayQuantity.divide(THOUSAND, SCALE, RoundingMode.HALF_UP);
            case ML -> displayQuantity.divide(THOUSAND, SCALE, RoundingMode.HALF_UP);
            case UNIT, KG, LITRE -> displayQuantity;
            default -> throw new IllegalArgumentException("Unsupported unit: " + displayUnit);
        };

        base = base.setScale(SCALE, RoundingMode.HALF_UP);
        if (base.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Quantity is too small.");
        }
        return base;
    }

    /** Converts a base quantity back into the unit shown on the bill. */
    public BigDecimal fromBase(BigDecimal baseQuantity, String displayUnit) {
        BigDecimal value = baseQuantity == null ? BigDecimal.ZERO : baseQuantity;
        String unit = displayUnit == null ? UNIT : displayUnit.trim().toUpperCase();

        BigDecimal shown = switch (unit) {
            case G, ML -> value.multiply(THOUSAND);
            default -> value;
        };
        return shown.setScale(SCALE, RoundingMode.HALF_UP).stripTrailingZeros();
    }

    public BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
