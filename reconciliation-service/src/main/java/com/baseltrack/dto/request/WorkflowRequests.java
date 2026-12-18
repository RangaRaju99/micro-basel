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

/** Validated input contracts for reconciliation, variance, exception and approval workflows.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public final class WorkflowRequests {
    private WorkflowRequests() {
    }

        /**
     * Models reconciliation item data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record ReconciliationItemRequest(
            @NotBlank @Size(max = 100) String itemCode,
            @NotNull BigDecimal expectedValue,
            @NotNull BigDecimal actualValue) {
    }

        /**
     * Models execute reconciliation data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record ExecuteReconciliationRequest(
            @NotNull LocalDate reportingPeriod,
            @NotBlank @Size(max = 255) String sourceReference,
            @NotEmpty List<@Valid ReconciliationItemRequest> items) {
    }

        /**
     * Models create variance data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CreateVarianceRequest(
            @NotNull @Positive Long reconciliationRunId,
            @NotBlank @Size(max = 255) String analysisReference,
            @NotNull BigDecimal varianceAmount,
            @NotBlank @Size(max = 4000) String explanation) {
    }

        /**
     * Models create business exception data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CreateBusinessExceptionRequest(
            @NotNull @Positive Long categoryId,
            @Positive Long rootCauseId,
            @NotBlank @Size(max = 4000) String description) {
    }

        /**
     * Models create investigation data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CreateInvestigationRequest(
            @NotNull @Positive Long exceptionId,
            @NotNull @Positive Long assignedUserId) {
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
    public record InvestigationFindingsRequest(
            @NotBlank @Size(max = 4000) String findings) {
    }

        /**
     * Models create approval case data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CreateApprovalCaseRequest(
            @NotNull @Positive Long investigationId,
            @Size(max = 1000) String remarks) {
    }

        /**
     * Models approve case data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record ApproveCaseRequest(@Size(max = 1000) String remarks) {
    }

        /**
     * Models reject case data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record RejectCaseRequest(
            @NotBlank @Size(max = 1000) String remarks) {
    }
}
