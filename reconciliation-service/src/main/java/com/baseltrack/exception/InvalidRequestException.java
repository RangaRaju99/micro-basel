package com.baseltrack.exception;
/**
 * Represents or handles invalid request exception failures.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class InvalidRequestException extends RuntimeException {
    public InvalidRequestException(String message) { super(message); }
}
