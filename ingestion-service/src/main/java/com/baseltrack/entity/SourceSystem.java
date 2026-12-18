package com.baseltrack.entity;
import jakarta.persistence.*;
import java.time.Instant;
/**
 * Maps source system persistence data to the ingestion_schema schema. Table: source_systems. Database keys and indexes are managed by the service migrations.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="source_systems",schema="ingestion_schema")
public class SourceSystem extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=100) private String code;
 @Column(nullable=false,length=200) private String name;
 @Column(length=1000) private String description;
 @Column(nullable=false) private String status="ACTIVE";

 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getCode(){return code;} public void setCode(String v){code=v;}
 public String getName(){return name;} public void setName(String v){name=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}

}
