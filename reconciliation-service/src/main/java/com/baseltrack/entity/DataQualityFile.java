package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
/**
 * Maps data quality file persistence data to the reconciliation_schema schema. Table: data_quality_files. Database keys and indexes are managed by the service migrations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="data_quality_files",schema="reconciliation_schema")
public class DataQualityFile extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="bank_id",nullable=false) private Long bankId;
 @Column(name="original_file_name") private String originalFileName;
 @Column(name="storage_reference") private String storageReference;
 @Column(length=64) private String checksum;
 @Column(nullable=false) private String status="UPLOADED";

 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getBankId(){return bankId;} public void setBankId(Long v){bankId=v;}
 public String getOriginalFileName(){return originalFileName;} public void setOriginalFileName(String v){originalFileName=v;}
 public String getStorageReference(){return storageReference;} public void setStorageReference(String v){storageReference=v;}
 public String getChecksum(){return checksum;} public void setChecksum(String v){checksum=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}

}
