package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.Map;
/**
 * Models bulk upload data exchanged by the application.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record BulkUploadRequest(@Positive Long sourceSystemId,@Positive Long feedId,
 @NotNull LocalDate reportingPeriod,@Size(max=255) String fileName,
 Map<String,Object> uploadFileMetadata){}
