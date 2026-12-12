package com.baseltrack.enums;

public enum ProcessingStatus {
    PENDING,
    STRUCTURALLY_VALID,
    VALIDATION_FAILED,
    PROCESSING,
    PROCESSED,
    FAILED,
    INFRASTRUCTURE_FAILED,
    REPROCESSING,
    RETRYING,
    AWAITING_DQ
}
