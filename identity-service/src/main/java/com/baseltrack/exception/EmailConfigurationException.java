package com.baseltrack.exception;

public class EmailConfigurationException extends ServiceUnavailableException {
    public EmailConfigurationException(String message) {
        super(message);
    }
}
