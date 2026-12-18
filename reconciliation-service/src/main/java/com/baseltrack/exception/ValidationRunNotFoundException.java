package com.baseltrack.exception;

/**
 * Represents or handles validation run not found exception failures.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class ValidationRunNotFoundException extends ResourceNotFoundException {
    public ValidationRunNotFoundException(Long runId) {
        super("Validation run not found: " + runId);
    }
}
