package com.baseltrack.exception;
/**
 * Represents or handles invalid state exception failures.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class InvalidStateException extends RuntimeException {
    public InvalidStateException(String message) { super(message); }
}
