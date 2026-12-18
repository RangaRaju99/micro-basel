package com.baseltrack.dto.request;
import jakarta.validation.constraints.NotBlank;
/**
 * Models reset token data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record ResetTokenRequest(@NotBlank(message="Reset token is required") String token) {}
