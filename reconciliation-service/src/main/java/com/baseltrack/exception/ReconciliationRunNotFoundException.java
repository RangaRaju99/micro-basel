package com.baseltrack.exception;

/** Raised when a reconciliation run is absent or outside the caller's bank scope.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class ReconciliationRunNotFoundException extends ResourceNotFoundException {
    public ReconciliationRunNotFoundException(Long id) {
        super("Reconciliation run not found: " + id);
    }
}
