package com.baseltrack.exception;
/**
 * Represents or handles reconciliation exception failures.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class ReconciliationException extends RuntimeException {
    public ReconciliationException(String message) { super(message); }
}
