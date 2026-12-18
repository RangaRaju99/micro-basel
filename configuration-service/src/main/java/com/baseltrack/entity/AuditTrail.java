package com.baseltrack.entity;
import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
/**
 * Maps audit trail persistence data to the configuration_schema schema. Table: audit_trails. Database keys and indexes are managed by the service migrations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="audit_trails",schema="configuration_schema")
public class AuditTrail extends BaseEntity {@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @Column(name="event_id",nullable=false,unique=true) private UUID eventId; @Column(name="actor_user_id") private Long actorUserId; @Column(name="bank_id") private Long bankId; @Column(nullable=false,length=100) private String module; @Column(nullable=false,length=100) private String action; @Column(name="entity_name",nullable=false,length=150) private String entityName; @Column(name="entity_id",nullable=false,length=150) private String entityId; @Column(name="old_value",columnDefinition="text") private String oldValue; @Column(name="new_value",columnDefinition="text") private String newValue; @Column(name="trace_id",length=128) private String traceId;  public Long getId(){return id;} public UUID getEventId(){return eventId;} public void setEventId(UUID v){eventId=v;} public Long getActorUserId(){return actorUserId;} public void setActorUserId(Long v){actorUserId=v;} public Long getBankId(){return bankId;} public void setBankId(Long v){bankId=v;} public String getModule(){return module;} public void setModule(String v){module=v;} public String getAction(){return action;} public void setAction(String v){action=v;} public String getEntityName(){return entityName;} public void setEntityName(String v){entityName=v;} public String getEntityId(){return entityId;} public void setEntityId(String v){entityId=v;} public String getOldValue(){return oldValue;} public void setOldValue(String v){oldValue=v;} public String getNewValue(){return newValue;} public void setNewValue(String v){newValue=v;} public String getTraceId(){return traceId;} public void setTraceId(String v){traceId=v;}  }
