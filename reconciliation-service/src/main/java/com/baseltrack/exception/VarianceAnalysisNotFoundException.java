package com.baseltrack.exception;

/** Raised when a variance analysis is absent or outside the caller's bank scope.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class VarianceAnalysisNotFoundException extends ResourceNotFoundException {
    public VarianceAnalysisNotFoundException(Long id) {
        super("Variance analysis not found: " + id);
    }
}
