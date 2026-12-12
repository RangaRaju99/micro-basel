package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="report_templates",schema="reporting_schema")
public class ReportTemplate {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=100) private String code;
 @Column(nullable=false,length=200) private String name;
 @Column(name="report_type",nullable=false,length=100) private String reportType;
 @Column(length=1000) private String description;
 @Column(nullable=false) private String status="ACTIVE";
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getCode(){return code;} public void setCode(String v){code=v;}
 public String getName(){return name;} public void setName(String v){name=v;}
 public String getReportType(){return reportType;} public void setReportType(String v){reportType=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
