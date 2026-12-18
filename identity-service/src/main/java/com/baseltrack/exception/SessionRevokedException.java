package com.baseltrack.exception; /**
 * Represents or handles session revoked exception failures.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class SessionRevokedException extends RuntimeException{public SessionRevokedException(String m){super(m);}}
