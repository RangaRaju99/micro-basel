package com.baseltrack.entity;
import jakarta.persistence.*;
import java.time.Instant;
/**
 * Maps ingestion schedule persistence data to the ingestion_schema schema. Table: ingestion_schedules. Database keys and indexes are managed by the service migrations.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="ingestion_schedules",schema="ingestion_schema")
public class IngestionSchedule extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="data_feed_id",nullable=false) private Long dataFeedId;
 @Column(name="cron_expression",nullable=false,length=100) private String cronExpression;
 @Column(nullable=false) private String status="ACTIVE";
 @Column(name="last_run_at") private Instant lastRunAt;
 @Column(name="next_run_at") private Instant nextRunAt;

 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getDataFeedId(){return dataFeedId;} public void setDataFeedId(Long v){dataFeedId=v;}
 public String getCronExpression(){return cronExpression;} public void setCronExpression(String v){cronExpression=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public Instant getLastRunAt(){return lastRunAt;} public void setLastRunAt(Instant v){lastRunAt=v;}
 public Instant getNextRunAt(){return nextRunAt;} public void setNextRunAt(Instant v){nextRunAt=v;}

}
