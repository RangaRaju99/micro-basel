package com.baseltrack.exception;

/** Raised when an approval transition is not valid for the current case state.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class InvalidApprovalStateException extends InvalidStateException {
    public InvalidApprovalStateException(String message) {
        super(message);
    }
}
