package com.baseltrack.exception;

/** Raised when an approval update loses a concurrent optimistic-lock race. */
public class ApprovalConflictException extends DataConflictException {
    public ApprovalConflictException() {
        super("The approval case changed concurrently; reload it before deciding");
    }
}
