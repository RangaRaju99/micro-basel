package com.baseltrack.entity;
import jakarta.persistence.*;
import java.time.Instant;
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
