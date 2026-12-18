package com.baseltrack.entity;
import jakarta.persistence.*;
/**
 * Maps data feed persistence data to the ingestion_schema schema. Table: data_feeds. Database keys and indexes are managed by the service migrations.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="data_feeds",schema="ingestion_schema")
public class DataFeed extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="source_system_id",nullable=false) private Long sourceSystemId;
 @Column(nullable=false,unique=true,length=100) private String code;
 @Column(nullable=false,length=200) private String name;
 @Column(name="feed_type",length=100) private String feedType;
 @Column(length=50) private String format;
 @Column(nullable=false) private String status="ACTIVE";
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getSourceSystemId(){return sourceSystemId;} public void setSourceSystemId(Long v){sourceSystemId=v;}
 public String getCode(){return code;} public void setCode(String v){code=v;}
 public String getName(){return name;} public void setName(String v){name=v;}
 public String getFeedType(){return feedType;} public void setFeedType(String v){feedType=v;}
 public String getFormat(){return format;} public void setFormat(String v){format=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
