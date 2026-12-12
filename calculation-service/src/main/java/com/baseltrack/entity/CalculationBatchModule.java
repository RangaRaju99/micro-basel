package com.baseltrack.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(
        name = "calculation_batch_modules",
        schema = "calculation_schema",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_calculation_batch_module",
                columnNames = {"batch_id", "module_type"}))
public class CalculationBatchModule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "batch_id", nullable = false)
    private Long batchId;

    @Column(name = "module_type", nullable = false, length = 100)
    private String moduleType;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "blocker_reason", columnDefinition = "text")
    private String blockerReason;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getBatchId() { return batchId; }
    public void setBatchId(Long batchId) { this.batchId = batchId; }
    public String getModuleType() { return moduleType; }
    public void setModuleType(String moduleType) { this.moduleType = moduleType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getBlockerReason() { return blockerReason; }
    public void setBlockerReason(String blockerReason) { this.blockerReason = blockerReason; }
    public Instant getCreatedAt() { return createdAt; }
}
