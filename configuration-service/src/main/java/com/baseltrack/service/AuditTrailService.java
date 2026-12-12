package com.baseltrack.service;
import com.baseltrack.dto.request.*; import com.baseltrack.dto.response.*;
import java.time.Instant;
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
