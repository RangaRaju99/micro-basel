package com.baseltrack.exception;

/** Raised when the authenticated caller is not the assigned investigator. */
public class InvalidInvestigatorException extends BankAccessDeniedException {
    public InvalidInvestigatorException() {
        super("Only the assigned investigator may submit findings");
    }
}
