package com.baseltrack.exception;
/**
 * Represents or handles data conflict exception failures.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class DataConflictException extends RuntimeException {
    public DataConflictException(String message) { super(message); }
}
