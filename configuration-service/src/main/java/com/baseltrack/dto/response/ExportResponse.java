package com.baseltrack.dto.response;
import java.time.Instant;
/**
 * Models export data exchanged by the application.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record ExportResponse(String fileName,String contentType,long fileSize,
 String storageReference,Instant generatedAt) {}
