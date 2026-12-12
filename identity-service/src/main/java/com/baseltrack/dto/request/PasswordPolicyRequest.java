package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
public record PasswordPolicyRequest(@Min(8) @Max(128) int minLength,
 @Min(8) @Max(128) int maxLength, @Min(1) int passwordExpiryDays,
 @Min(1) @Max(20) int lockoutAttempts,
 @NotNull ComplexityRules complexityRules) {
 public record ComplexityRules(boolean uppercase, boolean lowercase, boolean digit, boolean special) {}
}
