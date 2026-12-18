package com.baseltrack.dto.response;
import java.time.Instant;
/**
 * Models schedule run data exchanged by the application.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record ScheduleRunResponse(Long id,Long scheduleId,Instant startedAt,Instant endedAt,String status,String summary,String failureCategory){}
