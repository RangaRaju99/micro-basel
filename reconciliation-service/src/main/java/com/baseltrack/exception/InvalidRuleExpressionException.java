package com.baseltrack.exception;

/**
 * Represents or handles invalid rule expression exception failures.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class InvalidRuleExpressionException extends InvalidRequestException {
    public InvalidRuleExpressionException() {
        super("Validation rule expression is invalid or unsupported");
    }
}
