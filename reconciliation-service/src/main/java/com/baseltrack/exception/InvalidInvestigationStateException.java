package com.baseltrack.exception;

/** Raised when an investigation lifecycle transition is not permitted. */
public class InvalidInvestigationStateException extends InvalidStateException {
    public InvalidInvestigationStateException(String message) {
        super(message);
    }
}
