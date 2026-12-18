package com.baseltrack.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Maps workflow assignment history persistence data to the reporting_schema schema. Table: workflow_assignment_history. Database keys and indexes are managed by the service migrations.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity
@Table(name = "workflow_assignment_history", schema = "reporting_schema")
public class WorkflowAssignmentHistory extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "workflow_assignment_id", nullable = false)
    private Long workflowAssignmentId;

    @Column(name = "actor_user_id", nullable = false)
    private Long actorUserId;

    @Column(name = "assigned_user_id")
    private Long assignedUserId;

    @Column(name = "assigned_role", nullable = false, length = 100)
    private String assignedRole;

    @Column(nullable = false, length = 30)
    private String action;

    @Column(name = "report_version", nullable = false)
    private int reportVersion;

    @Column(name = "trace_id", length = 100)
    private String traceId;



    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getWorkflowAssignmentId() { return workflowAssignmentId; }
    public void setWorkflowAssignmentId(Long workflowAssignmentId) { this.workflowAssignmentId = workflowAssignmentId; }
    public Long getActorUserId() { return actorUserId; }
    public void setActorUserId(Long actorUserId) { this.actorUserId = actorUserId; }
    public Long getAssignedUserId() { return assignedUserId; }
    public void setAssignedUserId(Long assignedUserId) { this.assignedUserId = assignedUserId; }
    public String getAssignedRole() { return assignedRole; }
    public void setAssignedRole(String assignedRole) { this.assignedRole = assignedRole; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public int getReportVersion() { return reportVersion; }
    public void setReportVersion(int reportVersion) { this.reportVersion = reportVersion; }
    public String getTraceId() { return traceId; }
    public void setTraceId(String traceId) { this.traceId = traceId; }

}
