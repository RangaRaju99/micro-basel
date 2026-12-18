package com.baseltrack.service;
/**
 * Defines or coordinates audit business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface AuditService {void record(Long actor,String action,String entity,String entityId,String traceId);}
