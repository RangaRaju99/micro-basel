package com.baseltrack.dto.response;
import java.time.Instant; import java.util.UUID;
/**
 * Models session data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record SessionResponse(UUID sessionId,Long userId,Instant createdAt,Instant expiresAt,
 String status,Instant logoutAt,Instant revokedAt) {}
