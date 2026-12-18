package com.baseltrack.entity;

import jakarta.persistence.*;
import java.time.Instant;

/** Durable audit-oriented record for regulatory API actions owned by this service schema.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity
@Table(name = "regulatory_records")
public class RegulatoryRecord extends BaseEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false) private String resourceType;
    @Column(nullable=false) private String operation;
    @Column(nullable=false) private String status;


    @Column(columnDefinition="text") private String payload;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getResourceType(){return resourceType;} public void setResourceType(String v){resourceType=v;}
    public String getOperation(){return operation;} public void setOperation(String v){operation=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}


    public String getPayload(){return payload;} public void setPayload(String v){payload=v;}
}
