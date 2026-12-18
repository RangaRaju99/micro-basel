package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
/**
 * Models data feed update data exchanged by the application.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record DataFeedUpdateRequest(@NotBlank @Size(max=200) String feedName,
 @Size(max=100) String feedType,@Pattern(regexp="(?i)CSV|XML|JSON|XLSX") String fileFormat,
 @NotBlank @Pattern(regexp="ACTIVE|INACTIVE") String status){}
