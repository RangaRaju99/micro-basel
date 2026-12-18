package com.baseltrack.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Maps calculation batch persistence data to the calculation_schema schema. Table: calculation_batches. Database keys and indexes are managed by the service migrations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity
@Table(name = "calculation_batches", schema = "calculation_schema")
@AttributeOverride(
        name = "createdBy",
        column = @Column(name = "audit_created_by", length = 255))
public class CalculationBatch extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bank_id", nullable = false)
    private Long bankId;

    @Column(name = "reporting_period", nullable = false)
    private LocalDate reportingPeriod;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "failure_reason", columnDefinition = "text")
    private String failureReason;

    @Column(name = "created_by", nullable = false)
    private Long createdByUserId;

    @Column(name = "correlation_id", length = 128)
    private String correlationId;



    @Version
    private long version;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getBankId() { return bankId; }
    public void setBankId(Long bankId) { this.bankId = bankId; }
    public LocalDate getReportingPeriod() { return reportingPeriod; }
    public void setReportingPeriod(LocalDate reportingPeriod) { this.reportingPeriod = reportingPeriod; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
    public Long getCreatedByUserId() { return createdByUserId; }
    public void setCreatedByUserId(Long createdByUserId) { this.createdByUserId = createdByUserId; }
    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }

    public long getVersion() { return version; }
}
