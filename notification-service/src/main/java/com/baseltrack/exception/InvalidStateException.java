package com.baseltrack.exception;
/**
 * Represents or handles invalid state exception failures.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class InvalidStateException extends RuntimeException {
    public InvalidStateException(String message) { super(message); }
}
