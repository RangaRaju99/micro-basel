package com.baseltrack.repository;

import com.baseltrack.entity.WorkflowAssignment;
import com.baseltrack.entity.WorkflowInstance;
import com.baseltrack.entity.WorkflowStage;
import com.baseltrack.entity.RegulatoryReport;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Provides persistence access for workflow assignment records.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface WorkflowAssignmentRepository extends JpaRepository<WorkflowAssignment, Long> {
    List<WorkflowAssignment> findByStatus(String status);
    List<WorkflowAssignment> findByWorkflowStageId(Long workflowStageId);
    Optional<WorkflowAssignment> findFirstByWorkflowStageIdOrderByAssignedAtDesc(Long workflowStageId);

    @Query("select count(assignment) from WorkflowAssignment assignment, WorkflowStage stage, "
            + "WorkflowInstance workflow, RegulatoryReport report "
            + "where assignment.workflowStageId = stage.id and stage.workflowId = workflow.id "
            + "and report.id = workflow.reportId and report.bankId = :bankId "
            + "and assignment.status = 'PENDING'")
    long countPendingByBankId(@Param("bankId") Long bankId);
}
