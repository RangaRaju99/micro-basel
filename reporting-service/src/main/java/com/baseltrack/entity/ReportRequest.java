package com.baseltrack.entity; import jakarta.persistence.*; import java.time.*;
/**
 * Maps report persistence data to the reporting_schema schema. Table: report_requests. Database keys and indexes are managed by the service migrations.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="report_requests",schema="reporting_schema")
public class ReportRequest extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="report_type",nullable=false,length=100) private String reportType;
 @Column(name="report_name",nullable=false,length=200) private String reportName;
 @Column(name="reporting_period",nullable=false) private LocalDate reportingPeriod;
 @Column(name="bank_id",nullable=false) private Long bankId;
 @Column(nullable=false) private String priority="NORMAL";
 @Column(columnDefinition="text") private String remarks;
 @Column(nullable=false) private String status="PENDING";
 @Column(name="cancellation_reason",length=1000) private String cancellationReason;


 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getReportType(){return reportType;} public void setReportType(String v){reportType=v;}
 public String getReportName(){return reportName;} public void setReportName(String v){reportName=v;}
 public LocalDate getReportingPeriod(){return reportingPeriod;} public void setReportingPeriod(LocalDate v){reportingPeriod=v;}
 public Long getBankId(){return bankId;} public void setBankId(Long v){bankId=v;}
 public String getPriority(){return priority;} public void setPriority(String v){priority=v;}
 public String getRemarks(){return remarks;} public void setRemarks(String v){remarks=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public String getCancellationReason(){return cancellationReason;} public void setCancellationReason(String v){cancellationReason=v;}

}
