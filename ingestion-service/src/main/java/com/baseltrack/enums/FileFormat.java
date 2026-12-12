package com.baseltrack.enums;

public enum FileFormat {
    CSV,
    XML,
    JSON,
    XLSX;

    public String extension() {
        return "." + name().toLowerCase(java.util.Locale.ROOT);
    }
}
