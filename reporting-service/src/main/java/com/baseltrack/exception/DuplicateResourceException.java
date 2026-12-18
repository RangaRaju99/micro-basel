package com.baseltrack.exception;
/**
 * Represents or handles duplicate resource exception failures.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) { super(message); }
}
