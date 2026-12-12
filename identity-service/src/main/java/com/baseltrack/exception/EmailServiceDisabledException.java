package com.baseltrack.exception;

public class EmailServiceDisabledException extends ServiceUnavailableException {
    public EmailServiceDisabledException(String message) {
        super(message);
    }
}
