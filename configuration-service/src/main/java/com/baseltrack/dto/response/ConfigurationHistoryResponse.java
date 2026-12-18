package com.baseltrack.dto.response;
import java.time.Instant;
/**
 * Models configuration history data exchanged by the application.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record ConfigurationHistoryResponse(Long historyId,Long configurationId,String previousValue,
 String newValue,String previousDescription,String newDescription,String changedBy,
 Instant changedAt,String action,String traceId) {}
