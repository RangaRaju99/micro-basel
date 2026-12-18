package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
/**
 * Maps investigation finding persistence data to the reconciliation_schema schema. Table: investigation_findings. Database keys and indexes are managed by the service migrations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="investigation_findings",schema="reconciliation_schema")
public class InvestigationFinding extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="investigation_id",nullable=false) private Long investigationId;
 @Column(nullable=false,columnDefinition="text") private String finding;
 @Column(name="actor_user_id") private Long actorUserId;

 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getInvestigationId(){return investigationId;} public void setInvestigationId(Long v){investigationId=v;}
 public String getFinding(){return finding;} public void setFinding(String v){finding=v;}
 public Long getActorUserId(){return actorUserId;} public void setActorUserId(Long v){actorUserId=v;}

}
