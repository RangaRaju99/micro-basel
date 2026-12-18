package com.baseltrack.exception;

/** Raised when the authenticated caller is not the assigned investigator.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class InvalidInvestigatorException extends BankAccessDeniedException {
    public InvalidInvestigatorException() {
        super("Only the assigned investigator may submit findings");
    }
}
