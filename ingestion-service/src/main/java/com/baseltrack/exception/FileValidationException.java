package com.baseltrack.exception;
/**
 * Represents or handles file validation exception failures.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class FileValidationException extends RuntimeException {
    public FileValidationException(String message) { super(message); }
}
