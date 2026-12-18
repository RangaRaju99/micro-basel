package com.baseltrack.exception;

/** Raised when a requested exception category does not exist.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class ExceptionCategoryNotFoundException extends ResourceNotFoundException {
    public ExceptionCategoryNotFoundException(Long id) {
        super("Exception category not found: " + id);
    }
}
