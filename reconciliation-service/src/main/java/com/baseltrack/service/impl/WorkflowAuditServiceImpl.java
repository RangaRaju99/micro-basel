package com.baseltrack.service.impl;

import com.baseltrack.entity.RegulatoryRecord;
import com.baseltrack.repository.RegulatoryRecordRepository;
import com.baseltrack.service.WorkflowAuditService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/** Writes workflow audit events durably without exposing credentials or tokens.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class WorkflowAuditServiceImpl implements WorkflowAuditService {
    private final RegulatoryRecordRepository repository;
    private final ObjectMapper objectMapper;

    public WorkflowAuditServiceImpl(RegulatoryRecordRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void record(String resourceType, String operation, Long actorId, Object payload) {
        RegulatoryRecord record = new RegulatoryRecord();
        record.setResourceType(resourceType);
        record.setOperation(operation);
        record.setStatus("COMPLETED");


        try {
            record.setPayload(objectMapper.writeValueAsString(payload));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Workflow audit payload could not be serialized", exception);
        }
        repository.save(record);
    }
}
