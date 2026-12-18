package com.baseltrack.exception;

/** Raised when an approval case is absent or outside the caller's bank scope.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class ApprovalCaseNotFoundException extends ResourceNotFoundException {
    public ApprovalCaseNotFoundException(Long id) {
        super("Approval case not found: " + id);
    }
}
