package com.baseltrack.exception;
/**
 * Represents or handles data conflict exception failures.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class DataConflictException extends RuntimeException {
    public DataConflictException(String message) { super(message); }
}
