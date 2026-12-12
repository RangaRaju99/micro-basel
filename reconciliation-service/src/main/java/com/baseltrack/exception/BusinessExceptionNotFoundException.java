package com.baseltrack.exception;

/** Raised when a persisted business exception is absent or outside bank scope. */
public class BusinessExceptionNotFoundException extends ResourceNotFoundException {
    public BusinessExceptionNotFoundException(Long id) {
        super("Business exception not found: " + id);
    }
}
