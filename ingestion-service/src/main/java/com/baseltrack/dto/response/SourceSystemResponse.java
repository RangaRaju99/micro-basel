package com.baseltrack.dto.response;
import java.time.Instant;
/**
 * Models source system data exchanged by the application.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record SourceSystemResponse(Long id,String code,String name,String sourceType,String description,String status,Instant createdAt){}
