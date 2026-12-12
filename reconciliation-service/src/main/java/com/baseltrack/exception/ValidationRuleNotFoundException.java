package com.baseltrack.exception;

public class ValidationRuleNotFoundException extends ResourceNotFoundException {
    public ValidationRuleNotFoundException(Long ruleId) {
        super("Validation rule not found: " + ruleId);
    }
}
