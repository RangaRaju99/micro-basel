package com.baseltrack.service;
import com.baseltrack.dto.request.AuditTrailRequest;
import com.baseltrack.dto.response.AuditTrailResponse;
public interface InternalAuditService {
 AuditTrailResponse accept(String eventId,AuditTrailRequest request,String sourceService,
                            Long actorUserId,String traceId);
}
