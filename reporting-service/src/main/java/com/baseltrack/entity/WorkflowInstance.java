package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="workflow_instances",schema="reporting_schema")
public class WorkflowInstance {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="report_id",nullable=false) private Long reportId;
 @Column(nullable=false) private String status="PENDING";
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 @Column(name="completed_at") private Instant completedAt;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getReportId(){return reportId;} public void setReportId(Long v){reportId=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public Instant getCompletedAt(){return completedAt;} public void setCompletedAt(Instant v){completedAt=v;}
}
