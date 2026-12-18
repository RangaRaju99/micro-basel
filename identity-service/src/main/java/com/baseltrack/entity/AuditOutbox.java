package com.baseltrack.entity;
import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
/**
 * Maps audit outbox persistence data to the identity_schema schema. Table: audit_outbox. Database keys and indexes are managed by the service migrations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="audit_outbox",schema="identity_schema")
public class AuditOutbox extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="event_id",nullable=false,unique=true) private UUID eventId=UUID.randomUUID();
 @Column(name="actor_user_id") private Long actorUserId;
 @Column(nullable=false,length=100) private String action;
 @Column(nullable=false,length=100) private String module="IDENTITY";
 @Column(name="entity_name",nullable=false,length=150) private String entityName;
 @Column(name="entity_id",nullable=false,length=150) private String entityId;
 @Column(name="trace_id",length=128) private String traceId;

 @Column(nullable=false) private String status="PENDING";
  @Column(name="attempt_count",nullable=false) private int attemptCount;
  @Column(name="next_attempt_at",nullable=false) private Instant nextAttemptAt=Instant.now();
  @Column(name="claimed_at") private Instant claimedAt;
  @Column(name="delivered_at") private Instant deliveredAt;
  @Column(name="last_error_code",length=100) private String lastErrorCode;
  @Column(name="payload",columnDefinition="text") private String payload;
 public AuditOutbox(){}
 public AuditOutbox(Long actor,String action,String entity,String id,String trace){actorUserId=actor;this.action=action;entityName=entity;entityId=id;traceId=trace;}
 public UUID getEventId(){return eventId;} public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public int getAttemptCount(){return attemptCount;} public void setAttemptCount(int v){attemptCount=v;}
 public void incrementAttempt(){attemptCount++;nextAttemptAt=Instant.now().plusSeconds(30);}
 public Instant getNextAttemptAt(){return nextAttemptAt;} public void setNextAttemptAt(Instant v){nextAttemptAt=v;}
 public Instant getDeliveredAt(){return deliveredAt;} public void setDeliveredAt(Instant v){deliveredAt=v;}
 public String getLastErrorCode(){return lastErrorCode;} public void setLastErrorCode(String v){lastErrorCode=v;}
 public String getEntityName(){return entityName;} public String getEntityId(){return entityId;} public String getTraceId(){return traceId;} public Long getActorUserId(){return actorUserId;} public String getAction(){return action;}
}
