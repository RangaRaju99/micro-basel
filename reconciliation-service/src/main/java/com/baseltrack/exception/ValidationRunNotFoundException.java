package com.baseltrack.exception;

public class ValidationRunNotFoundException extends ResourceNotFoundException {
    public ValidationRunNotFoundException(Long runId) {
        super("Validation run not found: " + runId);
    }
}
