package com.baseltrack.dto.response;
import java.time.Instant;
/**
 * Models code master data exchanged by the application.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record CodeMasterResponse(Long codeId,String codeType,String codeValue,String codeDescription,String status,Instant createdAt,Instant updatedAt) {}
