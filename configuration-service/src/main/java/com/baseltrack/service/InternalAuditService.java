package com.baseltrack.service;
import com.baseltrack.dto.request.AuditTrailRequest;
import com.baseltrack.dto.response.AuditTrailResponse;
/**
 * Defines or coordinates internal audit business operations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface InternalAuditService {
 AuditTrailResponse accept(String eventId,AuditTrailRequest request,String sourceService,
                            Long actorUserId,String traceId);
}
