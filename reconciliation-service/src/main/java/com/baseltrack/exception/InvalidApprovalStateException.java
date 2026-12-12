package com.baseltrack.exception;

/** Raised when an approval transition is not valid for the current case state. */
public class InvalidApprovalStateException extends InvalidStateException {
    public InvalidApprovalStateException(String message) {
        super(message);
    }
}
