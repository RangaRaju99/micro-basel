package com.baseltrack.dto.response;
public record PasswordPolicyResponse(int minLength,int maxLength,int passwordExpiryDays,int lockoutAttempts,
 ComplexityRules complexityRules) {
 public record ComplexityRules(boolean uppercase,boolean lowercase,boolean digit,boolean special) {}
}
