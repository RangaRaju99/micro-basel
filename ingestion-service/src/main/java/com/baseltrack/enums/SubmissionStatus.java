package com.baseltrack.enums;

/**
 * Defines the supported submission status values.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Constrains this state or option set to the declared values.
 */
public enum SubmissionStatus {
    RECEIVED,
    STRUCTURALLY_VALID,
    VALIDATION_FAILED,
    DQ_PENDING,
    ARCHIVED
}
