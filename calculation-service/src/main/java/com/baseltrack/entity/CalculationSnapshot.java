package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="calculation_snapshots",schema="calculation_schema")
public class CalculationSnapshot {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="calculation_run_id",nullable=false) private Long calculationRunId;
 @Column(name="snapshot_reference",nullable=false) private String snapshotReference;
 @Column(name="content_hash",nullable=false,length=64) private String contentHash;
 @Column(name="created_by") private Long createdBy;
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getCalculationRunId(){return calculationRunId;} public void setCalculationRunId(Long v){calculationRunId=v;}
 public String getSnapshotReference(){return snapshotReference;} public void setSnapshotReference(String v){snapshotReference=v;}
 public String getContentHash(){return contentHash;} public void setContentHash(String v){contentHash=v;}
 public Long getCreatedBy(){return createdBy;} public void setCreatedBy(Long v){createdBy=v;}
 public Instant getCreatedAt(){return createdAt;}
}
