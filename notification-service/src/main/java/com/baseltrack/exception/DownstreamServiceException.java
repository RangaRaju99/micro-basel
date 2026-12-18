package com.baseltrack.exception;

/**
 * Represents or handles downstream service exception failures.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class DownstreamServiceException extends RuntimeException {
    private final int httpStatus;

    public DownstreamServiceException(String message) {
        this(message, 0);
    }

    public DownstreamServiceException(String message, int httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public DownstreamServiceException(String message, Throwable cause) {
        super(message, cause);
        this.httpStatus = 0;
    }

    public int httpStatus() {
        return httpStatus;
    }

    public boolean retryable() {
        return httpStatus == 408 || httpStatus == 429 || httpStatus >= 500;
    }
}
