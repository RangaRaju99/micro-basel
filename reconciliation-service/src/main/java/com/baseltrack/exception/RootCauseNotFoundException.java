package com.baseltrack.exception;

/** Raised when a requested root-cause master value does not exist.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class RootCauseNotFoundException extends ResourceNotFoundException {
    public RootCauseNotFoundException(Long id) {
        super("Root-cause value not found: " + id);
    }
}
