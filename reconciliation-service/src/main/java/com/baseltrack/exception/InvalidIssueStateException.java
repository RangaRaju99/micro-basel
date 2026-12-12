package com.baseltrack.exception;

public class InvalidIssueStateException extends InvalidStateException {
    public InvalidIssueStateException(String message) {
        super(message);
    }
}
