package com.baseltrack.service;

/** Persists audit events for domain state changes in the same transaction.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface WorkflowAuditService {
    void record(String resourceType, String operation, Long actorId, Object payload);
}
