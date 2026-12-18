package com.baseltrack.exception;

/** Raised when an investigation already has an approval case.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class DuplicateApprovalCaseException extends DuplicateResourceException {
    public DuplicateApprovalCaseException(Long investigationId) {
        super("An approval case already exists for investigation: " + investigationId);
    }
}
