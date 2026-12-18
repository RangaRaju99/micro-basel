package com.baseltrack.repository;

import com.baseltrack.entity.WorkflowAssignmentHistory;
import com.baseltrack.entity.WorkflowAssignment;
import com.baseltrack.entity.WorkflowStage;
import com.baseltrack.entity.WorkflowInstance;
import com.baseltrack.entity.RegulatoryReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Provides persistence access for workflow assignment history records.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface WorkflowAssignmentHistoryRepository extends JpaRepository<WorkflowAssignmentHistory, Long> {
    List<WorkflowAssignmentHistory> findByWorkflowAssignmentIdOrderByCreatedAt(Long assignmentId);

    @Query("select history from WorkflowAssignmentHistory history, WorkflowAssignment assignment, "
            + "WorkflowStage stage, WorkflowInstance workflow, RegulatoryReport report "
            + "where history.workflowAssignmentId = assignment.id "
            + "and assignment.workflowStageId = stage.id and stage.workflowId = workflow.id "
            + "and workflow.reportId = report.id and report.bankId = :bankId "
            + "order by history.createdAt desc")
    List<WorkflowAssignmentHistory> findAllByBankId(@Param("bankId") Long bankId);
}
