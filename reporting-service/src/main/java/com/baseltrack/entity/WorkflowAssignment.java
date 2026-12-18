package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
/**
 * Maps workflow assignment persistence data to the reporting_schema schema. Table: workflow_assignments. Database keys and indexes are managed by the service migrations.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="workflow_assignments",schema="reporting_schema")
public class WorkflowAssignment extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="workflow_stage_id",nullable=false) private Long workflowStageId;
 @Column(name="assigned_user_id") private Long assignedUserId;
 @Column(name="assigned_role",length=100) private String assignedRole;
 @Column(nullable=false) private String status="PENDING";
 @Column(name="assigned_at",nullable=false) private Instant assignedAt=Instant.now();
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getWorkflowStageId(){return workflowStageId;} public void setWorkflowStageId(Long v){workflowStageId=v;}
 public Long getAssignedUserId(){return assignedUserId;} public void setAssignedUserId(Long v){assignedUserId=v;}
 public String getAssignedRole(){return assignedRole;} public void setAssignedRole(String v){assignedRole=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
