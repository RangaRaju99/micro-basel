package com.baseltrack.exception;

/** Raised when an investigation assignee attempts to approve their own work. */
public class MakerCheckerViolationException extends BankAccessDeniedException {
    public MakerCheckerViolationException() {
        super("The assigned investigator cannot approve their own investigation");
    }
}
