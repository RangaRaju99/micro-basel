package com.baseltrack.dto.response;

import java.time.Instant;

/** One-time reset authorization returned after a valid recovery OTP. */
public record PasswordResetAuthorizationResponse(String authorizationToken, Instant expiresAt) {
}
