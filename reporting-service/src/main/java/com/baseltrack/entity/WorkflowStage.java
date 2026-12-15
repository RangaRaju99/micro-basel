package com.baseltrack.entity; import jakarta.persistence.*;
@Entity @Table(name="workflow_stages",schema="reporting_schema",uniqueConstraints=@UniqueConstraint(columnNames={"workflow_id","stage_code"}))
public class WorkflowStage extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="workflow_id",nullable=false) private Long workflowId;
 @Column(name="stage_code",nullable=false,length=100) private String stageCode;
 @Column(name="sequence_number",nullable=false) private int sequenceNumber;
 @Column(nullable=false) private String status="PENDING";
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getWorkflowId(){return workflowId;} public void setWorkflowId(Long v){workflowId=v;}
 public String getStageCode(){return stageCode;} public void setStageCode(String v){stageCode=v;}
 public int getSequenceNumber(){return sequenceNumber;} public void setSequenceNumber(int v){sequenceNumber=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
