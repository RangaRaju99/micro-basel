package com.baseltrack.exception;

/**
 * Represents or handles validation rule not found exception failures.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class ValidationRuleNotFoundException extends ResourceNotFoundException {
    public ValidationRuleNotFoundException(Long ruleId) {
        super("Validation rule not found: " + ruleId);
    }
}
