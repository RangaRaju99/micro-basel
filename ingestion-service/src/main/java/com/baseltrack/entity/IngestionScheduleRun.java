package com.baseltrack.entity;
import jakarta.persistence.*;
import java.time.Instant;
/**
 * Maps ingestion schedule run persistence data to the ingestion_schema schema. Table: ingestion_schedule_runs. Database keys and indexes are managed by the service migrations.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="ingestion_schedule_runs",schema="ingestion_schema")
public class IngestionScheduleRun extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="schedule_id",nullable=false) private Long scheduleId;
 @Column(name="started_at",nullable=false) private Instant startedAt=Instant.now();
 @Column(name="ended_at") private Instant endedAt;
 @Column(nullable=false) private String status;
 @Column(columnDefinition="text") private String summary;
 @Column(name="failure_details",columnDefinition="text") private String failureDetails;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getScheduleId(){return scheduleId;} public void setScheduleId(Long v){scheduleId=v;}
 public Instant getStartedAt(){return startedAt;} public void setStartedAt(Instant v){startedAt=v;}
 public Instant getEndedAt(){return endedAt;} public void setEndedAt(Instant v){endedAt=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public String getSummary(){return summary;} public void setSummary(String v){summary=v;}
 public String getFailureDetails(){return failureDetails;} public void setFailureDetails(String v){failureDetails=v;}
}
