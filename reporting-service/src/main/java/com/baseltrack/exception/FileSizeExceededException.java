package com.baseltrack.exception;
/**
 * Represents or handles file size exceeded exception failures.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class FileSizeExceededException extends RuntimeException {
    public FileSizeExceededException(String message) { super(message); }
}
