package com.baseltrack.exception;
/**
 * Represents or handles data conflict exception failures.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class DataConflictException extends RuntimeException {
    public DataConflictException(String message) { super(message); }
}
