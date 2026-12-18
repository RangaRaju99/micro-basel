package com.baseltrack.dto.response;
import java.time.Instant;
/**
 * Models submission error data exchanged by the application.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record SubmissionErrorResponse(Long id,Long submissionId,Integer rowNumber,String fieldName,String errorCode,String message,Instant createdAt){}
