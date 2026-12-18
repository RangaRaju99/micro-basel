package com.baseltrack.exception;
/**
 * Represents or handles duplicate resource exception failures.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) { super(message); }
}
