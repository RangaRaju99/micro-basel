package com.baseltrack.dto.response;
import java.time.Instant;
public record IngestionScheduleResponse(Long id,Long feedId,String scheduleName,String frequency,String executionTime,String status,Instant lastRunAt,Instant nextRunAt,Instant createdAt){}
