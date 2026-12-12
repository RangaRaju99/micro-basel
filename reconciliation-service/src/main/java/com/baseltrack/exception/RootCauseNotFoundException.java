package com.baseltrack.exception;

/** Raised when a requested root-cause master value does not exist. */
public class RootCauseNotFoundException extends ResourceNotFoundException {
    public RootCauseNotFoundException(Long id) {
        super("Root-cause value not found: " + id);
    }
}
