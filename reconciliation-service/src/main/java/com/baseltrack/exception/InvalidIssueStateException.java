package com.baseltrack.exception;

/**
 * Represents or handles invalid issue state exception failures.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class InvalidIssueStateException extends InvalidStateException {
    public InvalidIssueStateException(String message) {
        super(message);
    }
}
