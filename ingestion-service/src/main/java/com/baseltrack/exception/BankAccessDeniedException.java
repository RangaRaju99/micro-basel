package com.baseltrack.exception;
/**
 * Represents or handles bank access denied exception failures.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class BankAccessDeniedException extends RuntimeException {
    public BankAccessDeniedException(String message) { super(message); }
}
