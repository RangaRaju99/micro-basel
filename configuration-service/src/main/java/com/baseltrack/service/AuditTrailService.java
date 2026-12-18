package com.baseltrack.service;
import com.baseltrack.dto.request.*; import com.baseltrack.dto.response.*;
import java.time.Instant;
/**
 * Defines or coordinates audit trail business operations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface AuditTrailService {
 AuditTrailResponse create(AuditTrailRequest request,Long actorUserId,String traceId);
 AuditTrailResponse get(Long auditId);
 PageResponse<AuditTrailResponse> list(Long userId,String module,String action,Instant from,Instant to,int page,int size,String sortBy,String sortDirection);
 PageResponse<AuditTrailResponse> userActivity(Long userId,Instant from,Instant to,int page,int size);
 PageResponse<AuditTrailResponse> moduleActivity(Long moduleId,Instant from,Instant to,int page,int size);
 PageResponse<AuditTrailResponse> entityActivity(String entityName,String entityId,int page,int size);
 ExportResponse export(AuditExportRequest request,String traceId);
 AuditDashboardResponse dashboard(Instant from,Instant to);
}
