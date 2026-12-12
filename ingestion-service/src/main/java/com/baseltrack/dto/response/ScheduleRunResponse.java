package com.baseltrack.dto.response;
import java.time.Instant;
public record ScheduleRunResponse(Long id,Long scheduleId,Instant startedAt,Instant endedAt,String status,String summary,String failureCategory){}
