package com.baseltrack.exception;
/**
 * Represents or handles invalid state exception failures.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class InvalidStateException extends RuntimeException {
    public InvalidStateException(String message) { super(message); }
}
