package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
/**
 * Maps approval case persistence data to the reconciliation_schema schema. Table: approval_cases. Database keys and indexes are managed by the service migrations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="approval_cases",schema="reconciliation_schema")
public class ApprovalCase extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="investigation_id",nullable=false,unique=true) private Long investigationId;
 @Column(nullable=false) private String status="PENDING";
 @Column(name="actor_user_id") private Long actorUserId;
 @Column(length=1000) private String remarks;
 @Column(name="decided_at") private Instant decidedAt;
 @Version private long version;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getInvestigationId(){return investigationId;} public void setInvestigationId(Long v){investigationId=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public Long getActorUserId(){return actorUserId;} public void setActorUserId(Long v){actorUserId=v;}
 public String getRemarks(){return remarks;} public void setRemarks(String v){remarks=v;}
 public Instant getDecidedAt(){return decidedAt;} public void setDecidedAt(Instant v){decidedAt=v;}
}
