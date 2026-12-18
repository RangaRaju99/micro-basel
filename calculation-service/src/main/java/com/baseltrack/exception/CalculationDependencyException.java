package com.baseltrack.exception;
/**
 * Represents or handles calculation dependency exception failures.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class CalculationDependencyException extends RuntimeException {
    public CalculationDependencyException(String message) { super(message); }
}
