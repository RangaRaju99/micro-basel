package com.baseltrack.enums;

import java.util.Locale;

/**
 * Defines the supported calculation module values.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Constrains this state or option set to the declared values.
 */
public enum CalculationModule {
    RWA,
    CAPITAL,
    LIQUIDITY,
    LEVERAGE;

    public static CalculationModule fromRequest(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Calculation module is required");
        }
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Unsupported calculation module");
        }
    }
}
