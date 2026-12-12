package com.baseltrack.exception;

/** Raised when an approval case is absent or outside the caller's bank scope. */
public class ApprovalCaseNotFoundException extends ResourceNotFoundException {
    public ApprovalCaseNotFoundException(Long id) {
        super("Approval case not found: " + id);
    }
}
