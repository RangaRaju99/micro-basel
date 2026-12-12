package com.baseltrack.exception;

public class ValidationIssueNotFoundException extends ResourceNotFoundException {
    public ValidationIssueNotFoundException(Long issueId) {
        super("Validation issue not found: " + issueId);
    }
}
