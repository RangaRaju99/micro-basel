package com.baseltrack.enums;

/** Persisted investigation lifecycle states used by this service.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Constrains this state or option set to the declared values.
 */
public enum InvestigationStatus {
    OPEN,
    SUBMITTED,
    APPROVED,
    REJECTED
}
