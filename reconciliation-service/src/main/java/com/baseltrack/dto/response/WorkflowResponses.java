package com.baseltrack.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** Typed response contracts for the non-DQ Reconciliation APIs.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public final class WorkflowResponses {
    private WorkflowResponses() {
    }

        /**
     * Models page metadata data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record PageMetadata(int page, int size, long totalElements, int totalPages, boolean first, boolean last) {
    }

        /**
     * Models reconciliation run data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record ReconciliationRunResponse(
            Long id, Long bankId, LocalDate reportingPeriod, String status,
            String sourceReference, Instant startedAt, Instant endedAt, String blockReason) {
    }

        /**
     * Models reconciliation result data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record ReconciliationResultResponse(
            Long id, Long reconciliationRunId, String itemCode,
            BigDecimal expectedValue, BigDecimal actualValue, BigDecimal variance, String status) {
    }

        /**
     * Models reconciliation envelope data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record ReconciliationEnvelope(
            ReconciliationRunResponse reconciliation, List<ReconciliationResultResponse> results) {
    }

        /**
     * Models reconciliations envelope data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record ReconciliationsEnvelope(
            List<ReconciliationRunResponse> reconciliations, PageMetadata page) {
    }

        /**
     * Models variance analysis data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record VarianceAnalysisResponse(
            Long id, Long reconciliationRunId, String analysisReference, BigDecimal varianceAmount,
            String explanation, String status, Instant createdAt) {
    }

        /**
     * Models variance envelope data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record VarianceEnvelope(VarianceAnalysisResponse variance) {
    }

        /**
     * Models exception master data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record ExceptionMasterResponse(Long id, String code, String name, String status) {
    }

        /**
     * Models exception masters envelope data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record ExceptionMastersEnvelope(List<ExceptionMasterResponse> categories) {
    }

        /**
     * Models root cause data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record RootCauseResponse(Long id, String code, String name, String status) {
    }

        /**
     * Models root causes envelope data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record RootCausesEnvelope(List<RootCauseResponse> rootCauses) {
    }

        /**
     * Models business exception data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record BusinessExceptionResponse(
            Long id, Long categoryId, Long rootCauseId, Long bankId,
            String description, String status, Instant createdAt) {
    }

        /**
     * Models business exception envelope data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record BusinessExceptionEnvelope(BusinessExceptionResponse exception) {
    }

        /**
     * Models business exceptions envelope data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record BusinessExceptionsEnvelope(
            List<BusinessExceptionResponse> exceptions, PageMetadata page) {
    }

        /**
     * Models investigation finding data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record InvestigationFindingResponse(
            Long id, Long investigationId, String finding, Long actorUserId, Instant createdAt) {
    }

        /**
     * Models investigation data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record InvestigationResponse(
            Long id, Long exceptionId, Long assignedUserId, String status,
            Instant createdAt, Instant completedAt, List<InvestigationFindingResponse> findings) {
    }

        /**
     * Models investigation envelope data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record InvestigationEnvelope(InvestigationResponse investigation) {
    }

        /**
     * Models investigations envelope data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record InvestigationsEnvelope(
            List<InvestigationResponse> investigations, PageMetadata page) {
    }

        /**
     * Models investigation findings data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record InvestigationFindingsResponse(
            Long investigationId, String status, List<InvestigationFindingResponse> findings) {
    }

        /**
     * Models approval case data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record ApprovalCaseResponse(
            Long id, Long investigationId, String status, Long actorUserId,
            String remarks, Instant decidedAt) {
    }

        /**
     * Models approval case envelope data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record ApprovalCaseEnvelope(ApprovalCaseResponse approval) {
    }

        /**
     * Models reconciliation dashboard data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record ReconciliationDashboardResponse(
            long reconciliationRuns, long openReconcilations, long variances) {
    }

        /**
     * Models exception dashboard data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record ExceptionDashboardResponse(
            long openExceptions, long openInvestigations, long pendingApprovals) {
    }
}
