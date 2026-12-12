package com.baseltrack.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="submission_errors",schema="ingestion_schema")
public class SubmissionError {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="submission_id",nullable=false) private Long submissionId;
 @Column(name="row_number") private Integer rowNumber;
 @Column(name="field_name",length=150) private String fieldName;
 @Column(name="error_code",nullable=false,length=100) private String errorCode;
 @Column(nullable=false,length=1000) private String message;
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getSubmissionId(){return submissionId;} public void setSubmissionId(Long v){submissionId=v;}
 public Integer getRowNumber(){return rowNumber;} public void setRowNumber(Integer v){rowNumber=v;}
 public String getFieldName(){return fieldName;} public void setFieldName(String v){fieldName=v;}
 public String getErrorCode(){return errorCode;} public void setErrorCode(String v){errorCode=v;}
 public String getMessage(){return message;} public void setMessage(String v){message=v;}
 public Instant getCreatedAt(){return createdAt;}
}
