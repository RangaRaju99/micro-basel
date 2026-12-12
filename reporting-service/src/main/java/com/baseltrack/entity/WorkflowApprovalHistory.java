package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="workflow_approval_history",schema="reporting_schema")
public class WorkflowApprovalHistory {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="workflow_stage_id",nullable=false) private Long workflowStageId;
 @Column(name="actor_user_id",nullable=false) private Long actorUserId;
 @Column(nullable=false,length=30) private String action;
 @Column(length=1000) private String remarks;
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getWorkflowStageId(){return workflowStageId;} public void setWorkflowStageId(Long v){workflowStageId=v;}
 public Long getActorUserId(){return actorUserId;} public void setActorUserId(Long v){actorUserId=v;}
 public String getAction(){return action;} public void setAction(String v){action=v;}
 public String getRemarks(){return remarks;} public void setRemarks(String v){remarks=v;}
 public Instant getCreatedAt(){return createdAt;}
}
