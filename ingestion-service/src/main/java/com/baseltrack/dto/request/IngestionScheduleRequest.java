package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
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
public record IngestionScheduleRequest(@NotBlank @Size(max=200) String scheduleName,
 @Positive Long feedId,@NotBlank @Pattern(regexp="DAILY|WEEKLY|MONTHLY") String frequency,
 @NotBlank @Pattern(regexp="([01][0-9]|2[0-3]):[0-5][0-9]") String executionTime,
 @NotBlank @Pattern(regexp="ACTIVE|PAUSED|INACTIVE") String status){}
