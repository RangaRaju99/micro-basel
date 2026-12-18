package com.baseltrack.exception;
/**
 * Represents or handles invalid query state exception failures.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class InvalidQueryStateException extends RuntimeException {
    public InvalidQueryStateException(String message) { super(message); }
}
