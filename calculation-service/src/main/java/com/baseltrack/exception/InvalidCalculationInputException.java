package com.baseltrack.exception;
/**
 * Represents or handles invalid calculation input exception failures.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class InvalidCalculationInputException extends RuntimeException {
    public InvalidCalculationInputException(String message) { super(message); }
}
