package com.baseltrack.dto.response;
import java.time.*;
/**
 * Models submission data exchanged by the application.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record SubmissionResponse(Long id,Long bankId,Long dataFeedId,LocalDate reportingPeriod,String originalFileName,
 Long fileSize,String contentType,String checksum,String submissionStatus,String processingStatus,
 String validationStatus,String malwareScanStatus,Integer recordCount,int retryCount,Instant createdAt,Instant updatedAt){}
