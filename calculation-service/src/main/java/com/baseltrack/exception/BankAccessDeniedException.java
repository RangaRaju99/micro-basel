package com.baseltrack.exception;
/**
 * Represents or handles bank access denied exception failures.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class BankAccessDeniedException extends RuntimeException {
    public BankAccessDeniedException(String message) { super(message); }
}
