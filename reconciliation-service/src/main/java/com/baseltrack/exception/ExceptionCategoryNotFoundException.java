package com.baseltrack.exception;

/** Raised when a requested exception category does not exist. */
public class ExceptionCategoryNotFoundException extends ResourceNotFoundException {
    public ExceptionCategoryNotFoundException(Long id) {
        super("Exception category not found: " + id);
    }
}
