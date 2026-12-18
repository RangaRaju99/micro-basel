package com.baseltrack.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Models calculation responses data exchanged by the application.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public final class CalculationResponses {
    private CalculationResponses() {}

        /**
     * Models rwa calculation data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record RwaCalculationResponse(
            Long calculationId,
            RwaCalculationSummaryResponse rwaSummary,
            String executionStatus,
            String reason) {}

        /**
     * Models rwa calculation summary data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record RwaCalculationSummaryResponse(
            boolean available,
            BigDecimal exposureAmount,
            BigDecimal riskWeightedAssets,
            String reason) {}

        /**
     * Models capital calculation data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CapitalCalculationResponse(
            Long calculationId,
            CapitalCalculationSummaryResponse capitalSummary,
            String executionStatus,
            String reason) {}

        /**
     * Models capital calculation summary data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CapitalCalculationSummaryResponse(
            boolean available,
            BigDecimal tier1Capital,
            BigDecimal totalCapital,
            BigDecimal capitalRatio,
            String reason) {}

        /**
     * Models liquidity calculation data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record LiquidityCalculationResponse(
            Long calculationId,
            LiquidityCalculationSummaryResponse liquiditySummary,
            String executionStatus,
            String reason) {}

        /**
     * Models liquidity calculation summary data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record LiquidityCalculationSummaryResponse(
            boolean available,
            BigDecimal liquidityValue,
            BigDecimal liquidityRatio,
            String reason) {}

        /**
     * Models leverage calculation data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record LeverageCalculationResponse(
            Long calculationId,
            LeverageCalculationSummaryResponse leverageSummary,
            String executionStatus,
            String reason) {}

        /**
     * Models leverage calculation summary data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record LeverageCalculationSummaryResponse(
            boolean available,
            BigDecimal leverageExposure,
            BigDecimal leverageRatio,
            String reason) {}

        /**
     * Models calculation execution data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationExecutionResponse(
            CalculationExecutionSummaryResponse executionSummary,
            Long calculationBatchId) {}

        /**
     * Models calculation execution summary data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationExecutionSummaryResponse(
            String status,
            String reason,
            List<ModuleExecutionResponse> modules) {}

        /**
     * Models module execution data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record ModuleExecutionResponse(String module, String status, String reason) {}

        /**
     * Models calculation run data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationRunResponse(
            Long id,
            Long bankId,
            LocalDate reportingPeriod,
            String calculationType,
            String executionMode,
            String status,
            String inputReference,
            String ruleVersion,
            Instant startedAt,
            Instant endedAt,
            String failureDetails,
            int retryCount,
            long version,
            Instant createdAt) {}

        /**
     * Models calculation result data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationResultResponse(
            Long id,
            Long calculationRunId,
            String resultType,
            BigDecimal resultValue,
            String resultSummary,
            boolean approved,
            boolean locked,
            Instant createdAt) {}

        /**
     * Models rwa exposure data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record RwaExposureResponse(
            Long id,
            Long calculationRunId,
            BigDecimal exposureAmount,
            BigDecimal riskWeightedAssets) {}

        /**
     * Models calculation details data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationDetailsResponse(
            CalculationRunResponse calculation,
            List<CalculationResultResponse> results,
            List<RwaExposureResponse> rwa) {}

        /**
     * Models calculation list data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationListResponse(PageResponse<CalculationRunResponse> calculations) {}

        /**
     * Models calculation status data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationStatusResponse(Long calculationId, String status, String failureDetails) {}

        /**
     * Models calculation lifecycle data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationLifecycleResponse(Long calculationId, String status, String reason) {}

        /**
     * Models rwa summary data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record RwaSummaryResponse(
            List<RwaExposureResponse> results,
            String status,
            String reason) {}

        /**
     * Models rwa exposure list data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record RwaExposureListResponse(
            List<RwaExposureResponse> exposures,
            String status,
            String reason) {}

        /**
     * Models capital summary data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CapitalSummaryResponse(
            List<CapitalResultResponse> results,
            String status,
            String reason) {}

        /**
     * Models liquidity summary data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record LiquiditySummaryResponse(
            List<LiquidityResultResponse> results,
            String status,
            String reason) {}

        /**
     * Models leverage summary data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record LeverageSummaryResponse(
            List<LeverageResultResponse> results,
            String status,
            String reason) {}

        /**
     * Models capital result data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CapitalResultResponse(
            Long id,
            Long calculationRunId,
            BigDecimal tier1Capital,
            BigDecimal totalCapital,
            BigDecimal capitalRatio) {}

        /**
     * Models liquidity result data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record LiquidityResultResponse(
            Long id,
            Long calculationRunId,
            BigDecimal liquidityValue,
            BigDecimal liquidityRatio) {}

        /**
     * Models leverage result data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record LeverageResultResponse(
            Long id,
            Long calculationRunId,
            BigDecimal leverageExposure,
            BigDecimal leverageRatio) {}

        /**
     * Models calculation input validation data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationInputValidationResponse(
            boolean valid,
            boolean eligible,
            String status,
            List<String> missing,
            List<String> blockers) {}

        /**
     * Models calculation audit entry data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationAuditEntryResponse(
            Long id,
            Long calculationRunId,
            String action,
            Long actorUserId,
            String details,
            String previousStatus,
            String newStatus,
            String correlationId,
            Instant createdAt) {}

        /**
     * Models calculation audit data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationAuditResponse(List<CalculationAuditEntryResponse> audit) {}

        /**
     * Models calculation history data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationHistoryResponse(List<CalculationAuditEntryResponse> history) {}

        /**
     * Models calculation comparison item data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationComparisonItemResponse(
            Long calculationId,
            String status,
            String calculationType,
            String ruleVersion,
            BigDecimal difference,
            String comparabilityReason) {}

        /**
     * Models calculation comparison data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationComparisonResponse(
            boolean comparable,
            List<CalculationComparisonItemResponse> calculations,
            String reason) {}

        /**
     * Models module wise summary data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record ModuleWiseSummaryResponse(String module, long totalRuns, long completedRuns, long failedRuns) {}

        /**
     * Models calculation dashboard data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationDashboardResponse(
            long totalRuns,
            long successfulRuns,
            long failedRuns,
            long pendingRuns,
            long blockedRuns,
            long cancelledRuns,
            List<ModuleWiseSummaryResponse> moduleWiseSummary) {}

        /**
     * Models processing statistics data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record ProcessingStatisticsResponse(
            long totalRuns,
            long completedRuns,
            long failedRuns,
            long blockedRuns,
            long pendingRuns) {}

        /**
     * Models failed calculations data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record FailedCalculationsResponse(PageResponse<CalculationRunResponse> failed) {}

        /**
     * Models calculation approval data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationApprovalResponse(
            Long calculationId,
            String approvalStatus,
            Long actorUserId,
            String approvalRemarks,
            Instant decidedAt) {}

        /**
     * Models calculation rejection data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationRejectionResponse(
            Long calculationId,
            String approvalStatus,
            Long actorUserId,
            String rejectionReason,
            Instant decidedAt) {}

        /**
     * Models calculation lock data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationLockResponse(
            Long calculationId,
            String lockStatus,
            Long actorUserId,
            String lockRemarks,
            Instant changedAt) {}

        /**
     * Models calculation unlock data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationUnlockResponse(
            Long calculationId,
            String lockStatus,
            Long actorUserId,
            String unlockReason,
            Instant changedAt) {}

        /**
     * Models calculation export data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationExportResponse(
            String exportFormat,
            String status,
            Long calculationId,
            String fileName,
            String downloadUrl,
            String reason) {}

        /**
     * Models calculation snapshot data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationSnapshotResponse(
            Long snapshotId,
            Long calculationId,
            String snapshotReference,
            String contentHash,
            String status,
            Instant createdAt,
            String reason) {}

        /**
     * Models calculation snapshot file data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationSnapshotFileResponse(
            Long snapshotId,
            Long calculationId,
            String snapshotReference,
            String contentHash,
            String status,
            String reason) {}

        /**
     * Models dependency status data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record DependencyStatusResponse(String dependency, String status, String reason) {}

        /**
     * Models calculation dependency data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CalculationDependencyResponse(
            LocalDate reportingPeriod,
            boolean eligible,
            List<DependencyStatusResponse> dependencies) {}
}
