package com.baseltrack.dto.response;
import java.time.Instant;
import java.util.UUID;
public record AuditTrailResponse(Long auditId,UUID eventId,Long actorUserId,String moduleName,
 String action,String entityName,String entityId,Long bankId,String traceId,Instant eventTimestamp) {}
