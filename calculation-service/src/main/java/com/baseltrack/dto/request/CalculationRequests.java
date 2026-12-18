package com.baseltrack.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Models calculation requests data exchanged by the application.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public final class CalculationRequests {
    private CalculationRequests() {}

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
    public record RwaCalculationRequest(
            @NotNull LocalDate reportingPeriod,
            @NotNull @Positive Long bankId,
            @NotBlank @Size(max = 100) String calculationType,
            @NotBlank @Size(max = 50) String executionMode) {}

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
    public record CapitalCalculationRequest(
            @NotNull LocalDate reportingPeriod,
            @NotNull @Positive Long bankId,
            @NotBlank @Size(max = 100) String calculationType) {}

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
    public record LiquidityCalculationRequest(
            @NotNull LocalDate reportingPeriod,
            @NotNull @Positive Long bankId,
            @NotBlank @Size(max = 100) String scenarioType) {}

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
    public record LeverageCalculationRequest(
            @NotNull LocalDate reportingPeriod,
            @NotNull @Positive Long bankId) {}

        /**
     * Models full calculation data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record FullCalculationRequest(
            @NotNull LocalDate reportingPeriod,
            @NotNull @Positive Long bankId,
            @NotEmpty @Size(max = 4) List<@NotBlank String> modules) {}

        /**
     * Models recalculation data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record RecalculationRequest(@Size(max = 1000) String reason) {}

        /**
     * Models cancel calculation data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CancelCalculationRequest(@Size(max = 1000) String reason) {}

        /**
     * Models retry calculation data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record RetryCalculationRequest(@Size(max = 1000) String retryReason) {}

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
    public record CalculationInputValidationRequest(
            @NotNull LocalDate reportingPeriod,
            @NotNull @Positive Long bankId,
            @NotBlank @Size(max = 100) String moduleType) {}

        /**
     * Models compare calculation data exchanged by the application.
     *
     * Module: Basel IV Calculation Service
     *
     * Module Owner(s): Naveen
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CompareCalculationRequest(
            @Size(min = 2, max = 20) List<@NotNull @Positive Long> calculationRunIds,
            @Positive Long leftCalculationId,
            @Positive Long rightCalculationId) {
        public List<Long> requestedIds() {
            if (calculationRunIds != null && !calculationRunIds.isEmpty()) {
                if (calculationRunIds.stream().anyMatch(id -> id == null || id <= 0)) {
                    return List.of();
                }
                return List.copyOf(calculationRunIds);
            }
            if (leftCalculationId != null && rightCalculationId != null) {
                return List.of(leftCalculationId, rightCalculationId);
            }
            return List.of();
        }
    }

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
    public record CalculationApprovalRequest(
            @Size(max = 1000) String approvalRemarks,
            @Size(max = 1000) String reason) {
        public String remarks() {
            return firstNonBlank(approvalRemarks, reason);
        }
    }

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
    public record CalculationRejectionRequest(
            @Size(max = 1000) String rejectionReason,
            @Size(max = 1000) String reason) {
        public String rejectionReasonValue() {
            return firstNonBlank(rejectionReason, reason);
        }
    }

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
    public record CalculationLockRequest(
            @Size(max = 1000) String lockRemarks,
            @Size(max = 1000) String reason) {
        public String remarks() {
            return firstNonBlank(lockRemarks, reason);
        }
    }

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
    public record CalculationUnlockRequest(
            @Size(max = 1000) String unlockReason,
            @Size(max = 1000) String reason) {
        public String unlockReasonValue() {
            return firstNonBlank(unlockReason, reason);
        }
    }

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
    public record CalculationExportRequest(
            @Size(max = 20) String exportFormat,
            @Size(max = 20) String format,
            LocalDate reportingPeriod,
            @Size(max = 100) String moduleType,
            @Positive Long calculationId) {
        public String formatValue() {
            return firstNonBlank(exportFormat, format);
        }
    }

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
    public record CalculationSnapshotRequest(
            LocalDate reportingPeriod,
            @Size(max = 100) String moduleType,
            @Positive Long calculationId) {}

    private static String firstNonBlank(String preferred, String legacy) {
        if (preferred != null && !preferred.isBlank()) {
            return preferred;
        }
        return legacy;
    }
}
