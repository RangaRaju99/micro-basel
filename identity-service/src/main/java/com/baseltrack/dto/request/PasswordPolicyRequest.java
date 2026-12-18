package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
/**
 * Models password policy data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record PasswordPolicyRequest(@Min(8) @Max(128) int minLength,
 @Min(8) @Max(128) int maxLength, @Min(1) int passwordExpiryDays,
 @Min(1) @Max(20) int lockoutAttempts,
 @NotNull ComplexityRules complexityRules) {
  /**
  * Models complexity rules data exchanged by the application.
  *
  * Module: Identity & Access Service
  *
  * Module Owner(s): Raju, Charan, Subiksha
  *
  * Responsibilities:
  * - Defines the data shape and validation boundary for this contract.
  */
 public record ComplexityRules(boolean uppercase, boolean lowercase, boolean digit, boolean special) {}
}
