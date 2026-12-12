package com.baseltrack.exception;

/** Raised when an investigation already has an approval case. */
public class DuplicateApprovalCaseException extends DuplicateResourceException {
    public DuplicateApprovalCaseException(Long investigationId) {
        super("An approval case already exists for investigation: " + investigationId);
    }
}
