package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
/**
 * Maps query attachment persistence data to the notification_schema schema. Table: query_attachments. Database keys and indexes are managed by the service migrations.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="query_attachments",schema="notification_schema")
public class QueryAttachment extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="query_id",nullable=false) private Long queryId;
 @Column(name="original_file_name",nullable=false) private String originalFileName;
 @Column(name="storage_reference",nullable=false) private String storageReference;
 @Column(name="file_size",nullable=false) private Long fileSize;
 @Column(name="content_type",length=150) private String contentType;
 @Column(length=64) private String checksum;
 @Column(name="uploaded_user_id",nullable=false) private Long uploadedUserId;
 @Column(name="uploaded_at",nullable=false) private Instant uploadedAt=Instant.now();
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getQueryId(){return queryId;} public void setQueryId(Long v){queryId=v;}
 public String getOriginalFileName(){return originalFileName;} public void setOriginalFileName(String v){originalFileName=v;}
 public String getStorageReference(){return storageReference;} public void setStorageReference(String v){storageReference=v;}
 public Long getFileSize(){return fileSize;} public void setFileSize(Long v){fileSize=v;}
 public String getChecksum(){return checksum;} public void setChecksum(String v){checksum=v;}
 public Long getUploadedUserId(){return uploadedUserId;} public void setUploadedUserId(Long v){uploadedUserId=v;}
}
