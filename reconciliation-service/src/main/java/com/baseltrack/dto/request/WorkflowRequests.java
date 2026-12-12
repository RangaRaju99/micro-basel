package com.baseltrack.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Validated input contracts for reconciliation, variance, exception and approval workflows. */
public final class WorkflowRequests {
    private WorkflowRequests() {
    }

    public record ReconciliationItemRequest(
            @NotBlank @Size(max = 100) String itemCode,
            @NotNull BigDecimal expectedValue,
            @NotNull BigDecimal actualValue) {
    }

    public record ExecuteReconciliationRequest(
            @NotNull LocalDate reportingPeriod,
            @NotBlank @Size(max = 255) String sourceReference,
            @NotEmpty List<@Valid ReconciliationItemRequest> items) {
    }

    public record CreateVarianceRequest(
            @NotNull @Positive Long reconciliationRunId,
            @NotBlank @Size(max = 255) String analysisReference,
            @NotNull BigDecimal varianceAmount,
            @NotBlank @Size(max = 4000) String explanation) {
    }

    public record CreateBusinessExceptionRequest(
            @NotNull @Positive Long categoryId,
            @Positive Long rootCauseId,
            @NotBlank @Size(max = 4000) String description) {
    }

    public record CreateInvestigationRequest(
            @NotNull @Positive Long exceptionId,
            @NotNull @Positive Long assignedUserId) {
    }

    public record InvestigationFindingsRequest(
            @NotBlank @Size(max = 4000) String findings) {
    }

    public record CreateApprovalCaseRequest(
            @NotNull @Positive Long investigationId,
            @Size(max = 1000) String remarks) {
    }

    public record ApproveCaseRequest(@Size(max = 1000) String remarks) {
    }

    public record RejectCaseRequest(
            @NotBlank @Size(max = 1000) String remarks) {
    }
}
