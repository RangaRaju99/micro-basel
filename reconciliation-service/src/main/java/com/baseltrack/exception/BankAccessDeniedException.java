package com.baseltrack.exception;
/**
 * Represents or handles bank access denied exception failures.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class BankAccessDeniedException extends RuntimeException {
    public BankAccessDeniedException(String message) { super(message); }
}
