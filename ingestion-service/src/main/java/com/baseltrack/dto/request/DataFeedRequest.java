package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
/**
 * Models data feed data exchanged by the application.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record DataFeedRequest(@NotBlank @Size(max=100) String feedCode,
 @NotBlank @Size(max=200) String feedName,@Positive Long sourceSystemId,
 @Size(max=100) String feedType,@Pattern(regexp="(?i)CSV|XML|JSON|XLSX") String fileFormat,
 @NotBlank @Pattern(regexp="ACTIVE|INACTIVE") String status){}
