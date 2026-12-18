package com.baseltrack.dto.response;
import java.time.Instant;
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
public record ResetTokenResponse(boolean tokenValid,Instant expiryTime) {}
