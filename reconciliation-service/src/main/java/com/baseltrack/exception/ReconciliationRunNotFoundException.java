package com.baseltrack.exception;

/** Raised when a reconciliation run is absent or outside the caller's bank scope. */
public class ReconciliationRunNotFoundException extends ResourceNotFoundException {
    public ReconciliationRunNotFoundException(Long id) {
        super("Reconciliation run not found: " + id);
    }
}
