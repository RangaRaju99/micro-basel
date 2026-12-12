package com.baseltrack.service;

/** Persists audit events for domain state changes in the same transaction. */
public interface WorkflowAuditService {
    void record(String resourceType, String operation, Long actorId, Object payload);
}
