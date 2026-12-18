package com.baseltrack.exception;

/** Raised when an investigation is absent or outside the caller's bank scope.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class InvestigationNotFoundException extends ResourceNotFoundException {
    public InvestigationNotFoundException(Long id) {
        super("Investigation not found: " + id);
    }
}
