package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
/**
 * Maps query assignment persistence data to the notification_schema schema. Table: query_assignments. Database keys and indexes are managed by the service migrations.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="query_assignments",schema="notification_schema")
public class QueryAssignment extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="query_id",nullable=false) private Long queryId;
 @Column(name="assigned_user_id") private Long assignedUserId;
 @Column(name="assigned_role",length=100) private String assignedRole;
 @Column(name="actor_user_id") private Long actorUserId;
 @Column(name="assigned_at",nullable=false) private Instant assignedAt=Instant.now();
 @Column(name="released_at") private Instant releasedAt;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getQueryId(){return queryId;} public void setQueryId(Long v){queryId=v;}
 public Long getAssignedUserId(){return assignedUserId;} public void setAssignedUserId(Long v){assignedUserId=v;}
 public String getAssignedRole(){return assignedRole;} public void setAssignedRole(String v){assignedRole=v;}
 public Long getActorUserId(){return actorUserId;} public void setActorUserId(Long v){actorUserId=v;}
 public Instant getReleasedAt(){return releasedAt;} public void setReleasedAt(Instant v){releasedAt=v;}
}
