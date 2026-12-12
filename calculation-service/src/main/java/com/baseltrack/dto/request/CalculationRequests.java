package com.baseltrack.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class CalculationRequests {
    private CalculationRequests() {}

    public record RwaCalculationRequest(
            @NotNull LocalDate reportingPeriod,
            @NotNull @Positive Long bankId,
            @NotBlank @Size(max = 100) String calculationType,
            @NotBlank @Size(max = 50) String executionMode) {}

    public record CapitalCalculationRequest(
            @NotNull LocalDate reportingPeriod,
            @NotNull @Positive Long bankId,
            @NotBlank @Size(max = 100) String calculationType) {}

    public record LiquidityCalculationRequest(
            @NotNull LocalDate reportingPeriod,
            @NotNull @Positive Long bankId,
            @NotBlank @Size(max = 100) String scenarioType) {}

    public record LeverageCalculationRequest(
            @NotNull LocalDate reportingPeriod,
            @NotNull @Positive Long bankId) {}

    public record FullCalculationRequest(
            @NotNull LocalDate reportingPeriod,
            @NotNull @Positive Long bankId,
            @NotEmpty @Size(max = 4) List<@NotBlank String> modules) {}

    public record RecalculationRequest(@Size(max = 1000) String reason) {}

    public record CancelCalculationRequest(@Size(max = 1000) String reason) {}

    public record RetryCalculationRequest(@Size(max = 1000) String retryReason) {}

    public record CalculationInputValidationRequest(
            @NotNull LocalDate reportingPeriod,
            @NotNull @Positive Long bankId,
            @NotBlank @Size(max = 100) String moduleType) {}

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

    public record CalculationApprovalRequest(
            @Size(max = 1000) String approvalRemarks,
            @Size(max = 1000) String reason) {
        public String remarks() {
            return firstNonBlank(approvalRemarks, reason);
        }
    }

    public record CalculationRejectionRequest(
            @Size(max = 1000) String rejectionReason,
            @Size(max = 1000) String reason) {
        public String rejectionReasonValue() {
            return firstNonBlank(rejectionReason, reason);
        }
    }

    public record CalculationLockRequest(
            @Size(max = 1000) String lockRemarks,
            @Size(max = 1000) String reason) {
        public String remarks() {
            return firstNonBlank(lockRemarks, reason);
        }
    }

    public record CalculationUnlockRequest(
            @Size(max = 1000) String unlockReason,
            @Size(max = 1000) String reason) {
        public String unlockReasonValue() {
            return firstNonBlank(unlockReason, reason);
        }
    }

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
