package com.baseltrack.exception;

public class InvalidRuleExpressionException extends InvalidRequestException {
    public InvalidRuleExpressionException() {
        super("Validation rule expression is invalid or unsupported");
    }
}
