package com.baseltrack.exception;

/** Raised when a persisted business exception is absent or outside bank scope.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class BusinessExceptionNotFoundException extends ResourceNotFoundException {
    public BusinessExceptionNotFoundException(Long id) {
        super("Business exception not found: " + id);
    }
}
