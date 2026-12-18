package com.baseltrack.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Maps workflow approval history persistence data to the reporting_schema schema. Table: workflow_approval_history. Database keys and indexes are managed by the service migrations.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity
@Table(name = "workflow_approval_history", schema = "reporting_schema")
public class WorkflowApprovalHistory extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "workflow_stage_id", nullable = false)
    private Long workflowStageId;

    @Column(name = "actor_user_id")
    private Long actorUserId;

    @Column(name = "actor_type", nullable = false, length = 16)
    private String actorType = "USER";

    @Column(nullable = false, length = 30)
    private String action;

    @Column(nullable = false, length = 30)
    private String outcome;

    @Column(name = "report_version", nullable = false)
    private int reportVersion;

    @Column(name = "trace_id", length = 100)
    private String traceId;

    @Column(length = 1000)
    private String remarks;



    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getWorkflowStageId() { return workflowStageId; }
    public void setWorkflowStageId(Long workflowStageId) { this.workflowStageId = workflowStageId; }
    public Long getActorUserId() { return actorUserId; }
    public void setActorUserId(Long actorUserId) { this.actorUserId = actorUserId; }
    public String getActorType() { return actorType; }
    public void setActorType(String actorType) { this.actorType = actorType; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getOutcome() { return outcome; }
    public void setOutcome(String outcome) { this.outcome = outcome; }
    public int getReportVersion() { return reportVersion; }
    public void setReportVersion(int reportVersion) { this.reportVersion = reportVersion; }
    public String getTraceId() { return traceId; }
    public void setTraceId(String traceId) { this.traceId = traceId; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

}
