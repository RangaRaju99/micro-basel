package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
/**
 * Maps query clarification persistence data to the notification_schema schema. Table: query_clarifications. Database keys and indexes are managed by the service migrations.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="query_clarifications",schema="notification_schema")
public class QueryClarification extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="query_id",nullable=false) private Long queryId;
 @Column(name="request_text",nullable=false,columnDefinition="text") private String requestText;
 @Column(name="response_text",columnDefinition="text") private String responseText;
 @Column(name="requested_by",nullable=false) private Long requestedBy;
 @Column(name="responded_by") private Long respondedBy;
 @Column(name="requested_at",nullable=false) private Instant requestedAt=Instant.now();
 @Column(name="responded_at") private Instant respondedAt;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getQueryId(){return queryId;} public void setQueryId(Long v){queryId=v;}
 public String getRequestText(){return requestText;} public void setRequestText(String v){requestText=v;}
 public String getResponseText(){return responseText;} public void setResponseText(String v){responseText=v;}
 public Long getRequestedBy(){return requestedBy;} public void setRequestedBy(Long v){requestedBy=v;}
 public Long getRespondedBy(){return respondedBy;} public void setRespondedBy(Long v){respondedBy=v;}
 public void setRespondedAt(Instant v){respondedAt=v;}
}
