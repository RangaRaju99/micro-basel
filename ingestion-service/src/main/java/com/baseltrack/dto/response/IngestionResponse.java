package com.baseltrack.dto.response;import java.time.Instant;/**
 * Models ingestion data exchanged by the application.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record IngestionResponse(Long id,String name,String status,Instant createdAt){}
