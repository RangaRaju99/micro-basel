package com.baseltrack.exception;
/**
 * Represents or handles data conflict exception failures.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class DataConflictException extends RuntimeException {
    public DataConflictException(String message) { super(message); }
}
