package com.baseltrack.exception; /**
 * Represents or handles password policy violation exception failures.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class PasswordPolicyViolationException extends RuntimeException{public PasswordPolicyViolationException(String m){super(m);}}
