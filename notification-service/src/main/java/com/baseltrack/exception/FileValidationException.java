package com.baseltrack.exception;
/**
 * Represents or handles file validation exception failures.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class FileValidationException extends RuntimeException {
    public FileValidationException(String message) { super(message); }
}
