package com.baseltrack.exception;

public class EmailDeliveryException extends ServiceUnavailableException {
    public EmailDeliveryException(String message, Throwable cause) {
        super(message, cause);
    }
}
