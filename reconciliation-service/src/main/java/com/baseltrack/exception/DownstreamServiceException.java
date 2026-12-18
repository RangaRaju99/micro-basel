package com.baseltrack.exception;
/**
 * Represents or handles downstream service exception failures.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class DownstreamServiceException extends RuntimeException {
    public DownstreamServiceException(String message) { super(message); }
    public DownstreamServiceException(String message, Throwable cause) { super(message, cause); }
}
