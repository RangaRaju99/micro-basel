package com.baseltrack.exception; /**
 * Represents or handles invalid reset token exception failures.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class InvalidResetTokenException extends RuntimeException{public InvalidResetTokenException(String m){super(m);}}
