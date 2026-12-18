package com.baseltrack.dto.request;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
/**
 * Models logout data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record LogoutRequest(@NotNull(message="Session ID is required") UUID sessionId) {}
