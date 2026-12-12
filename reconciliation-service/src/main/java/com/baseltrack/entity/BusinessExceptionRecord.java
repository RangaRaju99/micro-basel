package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="business_exception_records",schema="reconciliation_schema")
public class BusinessExceptionRecord {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="category_id",nullable=false) private Long categoryId;
 @Column(name="root_cause_id") private Long rootCauseId;
 @Column(name="bank_id",nullable=false) private Long bankId;
 @Column(nullable=false,columnDefinition="text") private String description;
 @Column(nullable=false) private String status="OPEN";
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getCategoryId(){return categoryId;} public void setCategoryId(Long v){categoryId=v;}
 public Long getRootCauseId(){return rootCauseId;} public void setRootCauseId(Long v){rootCauseId=v;}
 public Long getBankId(){return bankId;} public void setBankId(Long v){bankId=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public Instant getCreatedAt(){return createdAt;}
}
