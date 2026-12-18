package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
/**
 * Maps investigation case persistence data to the reconciliation_schema schema. Table: investigation_cases. Database keys and indexes are managed by the service migrations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="investigation_cases",schema="reconciliation_schema")
public class InvestigationCase extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="exception_id",nullable=false) private Long exceptionId;
 @Column(name="assigned_user_id") private Long assignedUserId;
 @Column(nullable=false) private String status="OPEN";

 @Column(name="completed_at") private Instant completedAt;
 @Version private long version;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getExceptionId(){return exceptionId;} public void setExceptionId(Long v){exceptionId=v;}
 public Long getAssignedUserId(){return assignedUserId;} public void setAssignedUserId(Long v){assignedUserId=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}

 public Instant getCompletedAt(){return completedAt;} public void setCompletedAt(Instant v){completedAt=v;}
}
