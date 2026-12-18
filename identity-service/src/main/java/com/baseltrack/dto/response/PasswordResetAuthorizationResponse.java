package com.baseltrack.dto.response;

import java.time.Instant;

/** One-time reset authorization returned after a valid recovery OTP.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record PasswordResetAuthorizationResponse(String authorizationToken, Instant expiresAt) {
}
