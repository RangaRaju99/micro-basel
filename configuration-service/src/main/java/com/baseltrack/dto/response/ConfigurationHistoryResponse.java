package com.baseltrack.dto.response;
import java.time.Instant;
public record ConfigurationHistoryResponse(Long historyId,Long configurationId,String previousValue,
 String newValue,String previousDescription,String newDescription,String changedBy,
 Instant changedAt,String action,String traceId) {}
