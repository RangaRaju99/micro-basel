package com.baseltrack.dto.request;
import jakarta.validation.constraints.NotBlank;
/**
 * Models refresh token data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record RefreshTokenRequest(@NotBlank(message="Refresh token is required") String refreshToken) {}
