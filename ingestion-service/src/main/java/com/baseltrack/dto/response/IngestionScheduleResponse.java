package com.baseltrack.dto.response;
import java.time.Instant;
/**
 * Models ingestion schedule data exchanged by the application.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record IngestionScheduleResponse(Long id,Long feedId,String scheduleName,String frequency,String executionTime,String status,Instant lastRunAt,Instant nextRunAt,Instant createdAt){}
