package com.baseltrack.dto.response;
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
public record PasswordPolicyResponse(int minLength,int maxLength,int passwordExpiryDays,int lockoutAttempts,
 ComplexityRules complexityRules) {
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
 public record ComplexityRules(boolean uppercase,boolean lowercase,boolean digit,boolean special) {}
}
