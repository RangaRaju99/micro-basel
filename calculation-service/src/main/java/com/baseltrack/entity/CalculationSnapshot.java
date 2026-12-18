package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
/**
 * Maps calculation snapshot persistence data to the calculation_schema schema. Table: calculation_snapshots. Database keys and indexes are managed by the service migrations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="calculation_snapshots",schema="calculation_schema")
@AttributeOverride(name="createdBy", column=@Column(name="audit_created_by", length=255))
public class CalculationSnapshot extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="calculation_run_id",nullable=false) private Long calculationRunId;
 @Column(name="snapshot_reference",nullable=false) private String snapshotReference;
 @Column(name="content_hash",nullable=false,length=64) private String contentHash;
 @Column(name="created_by") private Long createdByUserId;

 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getCalculationRunId(){return calculationRunId;} public void setCalculationRunId(Long v){calculationRunId=v;}
 public String getSnapshotReference(){return snapshotReference;} public void setSnapshotReference(String v){snapshotReference=v;}
 public String getContentHash(){return contentHash;} public void setContentHash(String v){contentHash=v;}
 public Long getCreatedByUserId(){return createdByUserId;} public void setCreatedByUserId(Long v){createdByUserId=v;}

}
