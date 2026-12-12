package com.baseltrack.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class CalculationResponses {
    private CalculationResponses() {}

    public record RwaCalculationResponse(
            Long calculationId,
            RwaCalculationSummaryResponse rwaSummary,
            String executionStatus,
            String reason) {}

    public record RwaCalculationSummaryResponse(
            boolean available,
            BigDecimal exposureAmount,
            BigDecimal riskWeightedAssets,
            String reason) {}

    public record CapitalCalculationResponse(
            Long calculationId,
            CapitalCalculationSummaryResponse capitalSummary,
            String executionStatus,
            String reason) {}

    public record CapitalCalculationSummaryResponse(
            boolean available,
            BigDecimal tier1Capital,
            BigDecimal totalCapital,
            BigDecimal capitalRatio,
            String reason) {}

    public record LiquidityCalculationResponse(
            Long calculationId,
            LiquidityCalculationSummaryResponse liquiditySummary,
            String executionStatus,
            String reason) {}

    public record LiquidityCalculationSummaryResponse(
            boolean available,
            BigDecimal liquidityValue,
            BigDecimal liquidityRatio,
            String reason) {}

    public record LeverageCalculationResponse(
            Long calculationId,
            LeverageCalculationSummaryResponse leverageSummary,
            String executionStatus,
            String reason) {}

    public record LeverageCalculationSummaryResponse(
            boolean available,
            BigDecimal leverageExposure,
            BigDecimal leverageRatio,
            String reason) {}

    public record CalculationExecutionResponse(
            CalculationExecutionSummaryResponse executionSummary,
            Long calculationBatchId) {}

    public record CalculationExecutionSummaryResponse(
            String status,
            String reason,
            List<ModuleExecutionResponse> modules) {}

    public record ModuleExecutionResponse(String module, String status, String reason) {}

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

    public record CalculationResultResponse(
            Long id,
            Long calculationRunId,
            String resultType,
            BigDecimal resultValue,
            String resultSummary,
            boolean approved,
            boolean locked,
            Instant createdAt) {}

    public record RwaExposureResponse(
            Long id,
            Long calculationRunId,
            BigDecimal exposureAmount,
            BigDecimal riskWeightedAssets) {}

    public record CalculationDetailsResponse(
            CalculationRunResponse calculation,
            List<CalculationResultResponse> results,
            List<RwaExposureResponse> rwa) {}

    public record CalculationListResponse(PageResponse<CalculationRunResponse> calculations) {}

    public record CalculationStatusResponse(Long calculationId, String status, String failureDetails) {}

    public record CalculationLifecycleResponse(Long calculationId, String status, String reason) {}

    public record RwaSummaryResponse(
            List<RwaExposureResponse> results,
            String status,
            String reason) {}

    public record RwaExposureListResponse(
            List<RwaExposureResponse> exposures,
            String status,
            String reason) {}

    public record CapitalSummaryResponse(
            List<CapitalResultResponse> results,
            String status,
            String reason) {}

    public record LiquiditySummaryResponse(
            List<LiquidityResultResponse> results,
            String status,
            String reason) {}

    public record LeverageSummaryResponse(
            List<LeverageResultResponse> results,
            String status,
            String reason) {}

    public record CapitalResultResponse(
            Long id,
            Long calculationRunId,
            BigDecimal tier1Capital,
            BigDecimal totalCapital,
            BigDecimal capitalRatio) {}

    public record LiquidityResultResponse(
            Long id,
            Long calculationRunId,
            BigDecimal liquidityValue,
            BigDecimal liquidityRatio) {}

    public record LeverageResultResponse(
            Long id,
            Long calculationRunId,
            BigDecimal leverageExposure,
            BigDecimal leverageRatio) {}

    public record CalculationInputValidationResponse(
            boolean valid,
            boolean eligible,
            String status,
            List<String> missing,
            List<String> blockers) {}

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

    public record CalculationAuditResponse(List<CalculationAuditEntryResponse> audit) {}

    public record CalculationHistoryResponse(List<CalculationAuditEntryResponse> history) {}

    public record CalculationComparisonItemResponse(
            Long calculationId,
            String status,
            String calculationType,
            String ruleVersion,
            BigDecimal difference,
            String comparabilityReason) {}

    public record CalculationComparisonResponse(
            boolean comparable,
            List<CalculationComparisonItemResponse> calculations,
            String reason) {}

    public record ModuleWiseSummaryResponse(String module, long totalRuns, long completedRuns, long failedRuns) {}

    public record CalculationDashboardResponse(
            long totalRuns,
            long successfulRuns,
            long failedRuns,
            long pendingRuns,
            long blockedRuns,
            long cancelledRuns,
            List<ModuleWiseSummaryResponse> moduleWiseSummary) {}

    public record ProcessingStatisticsResponse(
            long totalRuns,
            long completedRuns,
            long failedRuns,
            long blockedRuns,
            long pendingRuns) {}

    public record FailedCalculationsResponse(PageResponse<CalculationRunResponse> failed) {}

    public record CalculationApprovalResponse(
            Long calculationId,
            String approvalStatus,
            Long actorUserId,
            String approvalRemarks,
            Instant decidedAt) {}

    public record CalculationRejectionResponse(
            Long calculationId,
            String approvalStatus,
            Long actorUserId,
            String rejectionReason,
            Instant decidedAt) {}

    public record CalculationLockResponse(
            Long calculationId,
            String lockStatus,
            Long actorUserId,
            String lockRemarks,
            Instant changedAt) {}

    public record CalculationUnlockResponse(
            Long calculationId,
            String lockStatus,
            Long actorUserId,
            String unlockReason,
            Instant changedAt) {}

    public record CalculationExportResponse(
            String exportFormat,
            String status,
            Long calculationId,
            String fileName,
            String downloadUrl,
            String reason) {}

    public record CalculationSnapshotResponse(
            Long snapshotId,
            Long calculationId,
            String snapshotReference,
            String contentHash,
            String status,
            Instant createdAt,
            String reason) {}

    public record CalculationSnapshotFileResponse(
            Long snapshotId,
            Long calculationId,
            String snapshotReference,
            String contentHash,
            String status,
            String reason) {}

    public record DependencyStatusResponse(String dependency, String status, String reason) {}

    public record CalculationDependencyResponse(
            LocalDate reportingPeriod,
            boolean eligible,
            List<DependencyStatusResponse> dependencies) {}
}
