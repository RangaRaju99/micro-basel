package com.baseltrack.exception;
public class BankAccessDeniedException extends RuntimeException {
    public BankAccessDeniedException(String message) { super(message); }
}
