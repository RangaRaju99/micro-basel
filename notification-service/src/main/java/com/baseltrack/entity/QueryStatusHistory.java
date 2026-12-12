package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="query_status_history",schema="notification_schema")
public class QueryStatusHistory {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="query_id",nullable=false) private Long queryId;
 @Column(name="previous_status",length=30) private String previousStatus;
 @Column(name="new_status",nullable=false,length=30) private String newStatus;
 @Column(name="actor_user_id") private Long actorUserId;
 @Column(length=1000) private String reason;
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getQueryId(){return queryId;} public void setQueryId(Long v){queryId=v;}
 public String getPreviousStatus(){return previousStatus;} public void setPreviousStatus(String v){previousStatus=v;}
 public String getNewStatus(){return newStatus;} public void setNewStatus(String v){newStatus=v;}
 public Long getActorUserId(){return actorUserId;} public void setActorUserId(Long v){actorUserId=v;}
 public String getReason(){return reason;} public void setReason(String v){reason=v;}
}
