package com.baseltrack.exception;

/** Raised when an investigation is absent or outside the caller's bank scope. */
public class InvestigationNotFoundException extends ResourceNotFoundException {
    public InvestigationNotFoundException(Long id) {
        super("Investigation not found: " + id);
    }
}
