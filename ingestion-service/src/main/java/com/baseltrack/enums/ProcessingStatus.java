package com.baseltrack.enums;

/**
 * Defines the supported processing status values.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Constrains this state or option set to the declared values.
 */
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
