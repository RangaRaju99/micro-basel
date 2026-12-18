package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
/**
 * Models reset password data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record ResetPasswordRequest(@NotBlank(message="Reset token is required") String token,
                                   @NotBlank(message="New password is required") String newPassword,
                                   @NotBlank(message="Password confirmation is required") String confirmPassword) {}
