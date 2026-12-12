package com.baseltrack.entity;

import jakarta.persistence.*;
import java.time.Instant;

/** Durable audit-oriented record for regulatory API actions owned by this service schema. */
@Entity
@Table(name = "regulatory_records")
public class RegulatoryRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false) private String resourceType;
    @Column(nullable=false) private String operation;
    @Column(nullable=false) private String status;
    @Column(nullable=false) private String createdBy;
    @Column(nullable=false) private Instant createdAt;
    @Column(columnDefinition="text") private String payload;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getResourceType(){return resourceType;} public void setResourceType(String v){resourceType=v;}
    public String getOperation(){return operation;} public void setOperation(String v){operation=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public String getCreatedBy(){return createdBy;} public void setCreatedBy(String v){createdBy=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
    public String getPayload(){return payload;} public void setPayload(String v){payload=v;}
}
