package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
/**
 * Maps query persistence data to the notification_schema schema. Table: query_responses. Database keys and indexes are managed by the service migrations.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="query_responses",schema="notification_schema")
public class QueryResponse extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="query_id",nullable=false) private Long queryId;
 @Column(name="response_text",nullable=false,columnDefinition="text") private String responseText;
 @Column(name="responding_user_id",nullable=false) private Long respondingUserId;

 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getQueryId(){return queryId;} public void setQueryId(Long v){queryId=v;}
 public String getResponseText(){return responseText;} public void setResponseText(String v){responseText=v;}
 public Long getRespondingUserId(){return respondingUserId;} public void setRespondingUserId(Long v){respondingUserId=v;}
}
