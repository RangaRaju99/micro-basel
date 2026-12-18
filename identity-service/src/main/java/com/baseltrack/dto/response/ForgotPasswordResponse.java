package com.baseltrack.dto.response;
import java.time.Instant;
/**
 * Models forgot password data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record ForgotPasswordResponse(Long resetRequestId,Instant expiryTime) {}
