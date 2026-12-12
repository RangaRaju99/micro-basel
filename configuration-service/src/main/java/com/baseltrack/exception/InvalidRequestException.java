package com.baseltrack.exception;
public class InvalidRequestException extends RuntimeException {
    public InvalidRequestException(String message) { super(message); }
}
