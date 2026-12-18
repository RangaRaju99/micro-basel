package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
/**
 * Maps calculation approval persistence data to the calculation_schema schema. Table: calculation_approvals. Database keys and indexes are managed by the service migrations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="calculation_approvals",schema="calculation_schema")
public class CalculationApproval extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="calculation_run_id",nullable=false) private Long calculationRunId;
 @Column(nullable=false,length=30) private String status;
 @Column(name="actor_user_id") private Long actorUserId;
 @Column(length=1000) private String reason;
 @Column(name="decided_at") private Instant decidedAt;

 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getCalculationRunId(){return calculationRunId;} public void setCalculationRunId(Long v){calculationRunId=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public Long getActorUserId(){return actorUserId;} public void setActorUserId(Long v){actorUserId=v;}
 public String getReason(){return reason;} public void setReason(String v){reason=v;}
 public Instant getDecidedAt(){return decidedAt;} public void setDecidedAt(Instant v){decidedAt=v;}
}
