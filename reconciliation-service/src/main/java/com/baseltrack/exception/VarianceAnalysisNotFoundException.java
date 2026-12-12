package com.baseltrack.exception;

/** Raised when a variance analysis is absent or outside the caller's bank scope. */
public class VarianceAnalysisNotFoundException extends ResourceNotFoundException {
    public VarianceAnalysisNotFoundException(Long id) {
        super("Variance analysis not found: " + id);
    }
}
