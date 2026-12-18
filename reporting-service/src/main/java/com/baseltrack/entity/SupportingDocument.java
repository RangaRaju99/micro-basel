package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
/**
 * Maps supporting document persistence data to the reporting_schema schema. Table: supporting_documents. Database keys and indexes are managed by the service migrations.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="supporting_documents",schema="reporting_schema")
public class SupportingDocument extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="report_id",nullable=false) private Long reportId;
 @Column(name="original_file_name",nullable=false) private String originalFileName;
 @Column(name="storage_reference",nullable=false) private String storageReference;
 @Column(name="file_size",nullable=false) private Long fileSize;
 @Column(name="content_type",length=150) private String contentType;
 @Column(length=64) private String checksum;
 @Column(name="uploaded_user_id",nullable=false) private Long uploadedUserId;
 @Column(name="verification_status",nullable=false) private String verificationStatus="UNVERIFIED";
 @Column(name="uploaded_at",nullable=false) private Instant uploadedAt=Instant.now();
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getReportId(){return reportId;} public void setReportId(Long v){reportId=v;}
 public String getOriginalFileName(){return originalFileName;} public void setOriginalFileName(String v){originalFileName=v;}
 public String getStorageReference(){return storageReference;} public void setStorageReference(String v){storageReference=v;}
 public Long getFileSize(){return fileSize;} public void setFileSize(Long v){fileSize=v;}
 public String getContentType(){return contentType;} public void setContentType(String v){contentType=v;}
 public String getChecksum(){return checksum;} public void setChecksum(String v){checksum=v;}
 public Long getUploadedUserId(){return uploadedUserId;} public void setUploadedUserId(Long v){uploadedUserId=v;}
 public String getVerificationStatus(){return verificationStatus;} public void setVerificationStatus(String v){verificationStatus=v;}
}
