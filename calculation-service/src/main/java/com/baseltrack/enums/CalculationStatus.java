package com.baseltrack.enums;

import java.util.Arrays;

/**
 * Defines the supported calculation status values.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Constrains this state or option set to the declared values.
 */
public enum CalculationStatus {
    BLOCKED,
    QUEUED,
    RUNNING,
    COMPLETED,
    FAILED,
    CANCELLED,
    RECALCULATING,
    RETRYING,
    REJECTED,
    LOCKED;

    public static CalculationStatus fromStored(String value) {
        return Arrays.stream(values())
                .filter(status -> status.name().equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Unknown persisted calculation status"));
    }
}
