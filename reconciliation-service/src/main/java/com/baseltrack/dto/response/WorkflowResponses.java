package com.baseltrack.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** Typed response contracts for the non-DQ Reconciliation APIs. */
public final class WorkflowResponses {
    private WorkflowResponses() {
    }

    public record PageMetadata(int page, int size, long totalElements, int totalPages, boolean first, boolean last) {
    }

    public record ReconciliationRunResponse(
            Long id, Long bankId, LocalDate reportingPeriod, String status,
            String sourceReference, Instant startedAt, Instant endedAt, String blockReason) {
    }

    public record ReconciliationResultResponse(
            Long id, Long reconciliationRunId, String itemCode,
            BigDecimal expectedValue, BigDecimal actualValue, BigDecimal variance, String status) {
    }

    public record ReconciliationEnvelope(
            ReconciliationRunResponse reconciliation, List<ReconciliationResultResponse> results) {
    }

    public record ReconciliationsEnvelope(
            List<ReconciliationRunResponse> reconciliations, PageMetadata page) {
    }

    public record VarianceAnalysisResponse(
            Long id, Long reconciliationRunId, String analysisReference, BigDecimal varianceAmount,
            String explanation, String status, Instant createdAt) {
    }

    public record VarianceEnvelope(VarianceAnalysisResponse variance) {
    }

    public record ExceptionMasterResponse(Long id, String code, String name, String status) {
    }

    public record ExceptionMastersEnvelope(List<ExceptionMasterResponse> categories) {
    }

    public record RootCauseResponse(Long id, String code, String name, String status) {
    }

    public record RootCausesEnvelope(List<RootCauseResponse> rootCauses) {
    }

    public record BusinessExceptionResponse(
            Long id, Long categoryId, Long rootCauseId, Long bankId,
            String description, String status, Instant createdAt) {
    }

    public record BusinessExceptionEnvelope(BusinessExceptionResponse exception) {
    }

    public record BusinessExceptionsEnvelope(
            List<BusinessExceptionResponse> exceptions, PageMetadata page) {
    }

    public record InvestigationFindingResponse(
            Long id, Long investigationId, String finding, Long actorUserId, Instant createdAt) {
    }

    public record InvestigationResponse(
            Long id, Long exceptionId, Long assignedUserId, String status,
            Instant createdAt, Instant completedAt, List<InvestigationFindingResponse> findings) {
    }

    public record InvestigationEnvelope(InvestigationResponse investigation) {
    }

    public record InvestigationsEnvelope(
            List<InvestigationResponse> investigations, PageMetadata page) {
    }

    public record InvestigationFindingsResponse(
            Long investigationId, String status, List<InvestigationFindingResponse> findings) {
    }

    public record ApprovalCaseResponse(
            Long id, Long investigationId, String status, Long actorUserId,
            String remarks, Instant decidedAt) {
    }

    public record ApprovalCaseEnvelope(ApprovalCaseResponse approval) {
    }

    public record ReconciliationDashboardResponse(
            long reconciliationRuns, long openReconcilations, long variances) {
    }

    public record ExceptionDashboardResponse(
            long openExceptions, long openInvestigations, long pendingApprovals) {
    }
}
