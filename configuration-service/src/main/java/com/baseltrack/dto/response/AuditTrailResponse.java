package com.baseltrack.dto.response;
import java.time.Instant;
import java.util.UUID;
/**
 * Models audit trail data exchanged by the application.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record AuditTrailResponse(Long auditId,UUID eventId,Long actorUserId,String moduleName,
 String action,String entityName,String entityId,Long bankId,String traceId,Instant eventTimestamp) {}
