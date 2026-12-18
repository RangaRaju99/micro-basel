package com.baseltrack.exception;
/**
 * Represents or handles file validation exception failures.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class FileValidationException extends RuntimeException {
    public FileValidationException(String message) { super(message); }
}
