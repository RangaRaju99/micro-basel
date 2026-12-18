package com.baseltrack.exception; /**
 * Represents or handles invalid credentials exception failures.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class InvalidCredentialsException extends RuntimeException{public InvalidCredentialsException(String m){super(m);}}
