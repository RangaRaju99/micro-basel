package com.baseltrack.exception;

/**
 * Represents or handles validation issue not found exception failures.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class ValidationIssueNotFoundException extends ResourceNotFoundException {
    public ValidationIssueNotFoundException(Long issueId) {
        super("Validation issue not found: " + issueId);
    }
}
