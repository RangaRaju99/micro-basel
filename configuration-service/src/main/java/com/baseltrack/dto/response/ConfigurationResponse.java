package com.baseltrack.dto.response;
import java.time.Instant;
/**
 * Models configuration data exchanged by the application.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record ConfigurationResponse(Long configId,String configKey,String configValue,Long moduleId,
 String description,String status,Instant createdAt,Instant updatedAt,long version) {}
