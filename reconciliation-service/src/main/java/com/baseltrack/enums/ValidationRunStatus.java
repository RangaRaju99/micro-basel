package com.baseltrack.enums;

/**
 * Defines the supported validation run status values.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Constrains this state or option set to the declared values.
 */
public enum ValidationRunStatus {
    RUNNING,
    COMPLETED,
    FAILED,
    BLOCKED
}
