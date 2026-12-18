package com.baseltrack.exception;

/** Raised when an investigation assignee attempts to approve their own work.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class MakerCheckerViolationException extends BankAccessDeniedException {
    public MakerCheckerViolationException() {
        super("The assigned investigator cannot approve their own investigation");
    }
}
