package com.baseltrack.exception; /**
 * Represents or handles account disabled exception failures.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class AccountDisabledException extends RuntimeException{public AccountDisabledException(String m){super(m);}}
