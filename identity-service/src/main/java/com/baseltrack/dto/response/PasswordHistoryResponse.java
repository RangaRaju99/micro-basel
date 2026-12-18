package com.baseltrack.dto.response;
import java.time.Instant;
/**
 * Models password history data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record PasswordHistoryResponse(Long historyId,Instant changedAt) {}
