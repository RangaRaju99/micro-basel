package com.baseltrack.dto.response;
import java.time.Instant;
/**
 * Models module data exchanged by the application.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record ModuleResponse(Long moduleId,String moduleCode,String moduleName,String moduleDescription,String status,Instant createdAt) {}
