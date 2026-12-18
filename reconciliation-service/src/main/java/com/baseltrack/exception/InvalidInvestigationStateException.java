package com.baseltrack.exception;

/** Raised when an investigation lifecycle transition is not permitted.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class InvalidInvestigationStateException extends InvalidStateException {
    public InvalidInvestigationStateException(String message) {
        super(message);
    }
}
