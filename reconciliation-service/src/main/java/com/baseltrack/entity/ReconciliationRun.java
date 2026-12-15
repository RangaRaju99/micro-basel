package com.baseltrack.entity; import jakarta.persistence.*; import java.time.*;
@Entity @Table(name="reconciliation_runs",schema="reconciliation_schema")
public class ReconciliationRun extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="bank_id",nullable=false) private Long bankId;
 @Column(name="reporting_period",nullable=false) private LocalDate reportingPeriod;
 @Column(nullable=false,length=30) private String status;
 @Column(name="started_at",nullable=false) private Instant startedAt=Instant.now();
 @Column(name="ended_at") private Instant endedAt;
 @Column(name="source_reference") private String sourceReference;
 @Version private long version;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getBankId(){return bankId;} public void setBankId(Long v){bankId=v;}
 public LocalDate getReportingPeriod(){return reportingPeriod;} public void setReportingPeriod(LocalDate v){reportingPeriod=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public String getSourceReference(){return sourceReference;} public void setSourceReference(String v){sourceReference=v;}
 public Instant getStartedAt(){return startedAt;}
 public Instant getEndedAt(){return endedAt;} public void setEndedAt(Instant v){endedAt=v;}
}
