package com.baseltrack.exception;
/**
 * Represents or handles bank access denied exception failures.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class BankAccessDeniedException extends RuntimeException {
    public BankAccessDeniedException(String message) { super(message); }
}
