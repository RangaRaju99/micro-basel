package com.baseltrack.enums;

/**
 * Defines the supported file format values.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Constrains this state or option set to the declared values.
 */
public enum FileFormat {
    CSV,
    XML,
    JSON,
    XLSX;

    public String extension() {
        return "." + name().toLowerCase(java.util.Locale.ROOT);
    }
}
