package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
/**
 * Maps calculation history persistence data to the calculation_schema schema. Table: calculation_history. Database keys and indexes are managed by the service migrations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="calculation_history",schema="calculation_schema")
public class CalculationHistory extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="calculation_run_id",nullable=false) private Long calculationRunId;
 @Column(nullable=false,length=100) private String action;
 @Column(name="actor_user_id") private Long actorUserId;
 @Column(columnDefinition="text") private String details;
 @Column(name="previous_status",length=30) private String previousStatus;
 @Column(name="new_status",length=30) private String newStatus;
 @Column(name="correlation_id",length=128) private String correlationId;

 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getCalculationRunId(){return calculationRunId;} public void setCalculationRunId(Long v){calculationRunId=v;}
 public String getAction(){return action;} public void setAction(String v){action=v;}
 public Long getActorUserId(){return actorUserId;} public void setActorUserId(Long v){actorUserId=v;}
 public String getDetails(){return details;} public void setDetails(String v){details=v;}
 public String getPreviousStatus(){return previousStatus;} public void setPreviousStatus(String v){previousStatus=v;}
 public String getNewStatus(){return newStatus;} public void setNewStatus(String v){newStatus=v;}
 public String getCorrelationId(){return correlationId;} public void setCorrelationId(String v){correlationId=v;}

}
