package com.baseltrack.exception; /**
 * Represents or handles invalid refresh token exception failures.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class InvalidRefreshTokenException extends RuntimeException{public InvalidRefreshTokenException(String m){super(m);}}
