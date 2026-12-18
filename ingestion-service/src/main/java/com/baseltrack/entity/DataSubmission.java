package com.baseltrack.entity;
import jakarta.persistence.*;
import java.time.*;
/**
 * Maps data submission persistence data to the ingestion_schema schema. Table: data_submissions. Database keys and indexes are managed by the service migrations.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="data_submissions",schema="ingestion_schema")
public class DataSubmission extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="bank_id",nullable=false) private Long bankId;
 @Column(name="data_feed_id",nullable=false) private Long dataFeedId;
 @Column(name="reporting_period",nullable=false) private LocalDate reportingPeriod;
 @Column(name="original_file_name") private String originalFileName;
 @Column(name="storage_reference") private String storageReference;
 @Column(name="file_size") private Long fileSize;
 @Column(name="content_type",length=150) private String contentType;
 @Column(length=64) private String checksum;
 @Column(name="submission_status",nullable=false) private String submissionStatus="RECEIVED";
 @Column(name="processing_status",nullable=false) private String processingStatus="PENDING";
 @Column(name="validation_status",nullable=false) private String validationStatus="PENDING";
 @Column(name="malware_scan_status",nullable=false) private String malwareScanStatus="UNVERIFIED";
 @Column(name="record_count") private Integer recordCount;
 @Column(name="retry_count",nullable=false) private int retryCount;


 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getBankId(){return bankId;} public void setBankId(Long v){bankId=v;}
 public Long getDataFeedId(){return dataFeedId;} public void setDataFeedId(Long v){dataFeedId=v;}
 public LocalDate getReportingPeriod(){return reportingPeriod;} public void setReportingPeriod(LocalDate v){reportingPeriod=v;}
 public String getOriginalFileName(){return originalFileName;} public void setOriginalFileName(String v){originalFileName=v;}
 public String getStorageReference(){return storageReference;} public void setStorageReference(String v){storageReference=v;}
 public Long getFileSize(){return fileSize;} public void setFileSize(Long v){fileSize=v;}
 public String getContentType(){return contentType;} public void setContentType(String v){contentType=v;}
 public String getChecksum(){return checksum;} public void setChecksum(String v){checksum=v;}
 public String getSubmissionStatus(){return submissionStatus;} public void setSubmissionStatus(String v){submissionStatus=v;}
 public String getProcessingStatus(){return processingStatus;} public void setProcessingStatus(String v){processingStatus=v;}
 public String getValidationStatus(){return validationStatus;} public void setValidationStatus(String v){validationStatus=v;}
 public String getMalwareScanStatus(){return malwareScanStatus;} public void setMalwareScanStatus(String v){malwareScanStatus=v;}
 public Integer getRecordCount(){return recordCount;} public void setRecordCount(Integer v){recordCount=v;}
 public int getRetryCount(){return retryCount;} public void setRetryCount(int v){retryCount=v;}

}
