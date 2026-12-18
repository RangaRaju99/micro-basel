package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="report_template_versions",schema="reporting_schema",uniqueConstraints=@UniqueConstraint(columnNames={"template_id","version"}/**
 * Maps report template version persistence data to the reporting_schema schema. Table: report_template_versions. Database keys and indexes are managed by the service migrations.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
))
public class ReportTemplateVersion extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="template_id",nullable=false) private Long templateId;
 @Column(nullable=false) private int version;
 @Column(name="content_reference") private String contentReference;
 @Column(nullable=false) private String status="DRAFT";

 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getTemplateId(){return templateId;} public void setTemplateId(Long v){templateId=v;}
 public int getVersion(){return version;} public void setVersion(int v){version=v;}
 public String getContentReference(){return contentReference;} public void setContentReference(String v){contentReference=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
