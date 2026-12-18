package com.baseltrack.repository;

import com.baseltrack.entity.WorkflowStage;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Provides persistence access for workflow stage records.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface WorkflowStageRepository extends JpaRepository<WorkflowStage, Long> {
    List<WorkflowStage> findByWorkflowIdOrderBySequenceNumber(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select stage from WorkflowStage stage where stage.workflowId = :workflowId order by stage.sequenceNumber")
    List<WorkflowStage> findByWorkflowIdForUpdate(@Param("workflowId") Long workflowId);
}
