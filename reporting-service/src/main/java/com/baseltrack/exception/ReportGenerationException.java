package com.baseltrack.exception;
/**
 * Represents or handles report generation exception failures.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class ReportGenerationException extends RuntimeException {
    public ReportGenerationException(String message) { super(message); }
}
