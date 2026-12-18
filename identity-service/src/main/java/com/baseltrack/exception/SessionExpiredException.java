package com.baseltrack.exception; /**
 * Represents or handles session expired exception failures.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class SessionExpiredException extends RuntimeException{public SessionExpiredException(String m){super(m);}}
