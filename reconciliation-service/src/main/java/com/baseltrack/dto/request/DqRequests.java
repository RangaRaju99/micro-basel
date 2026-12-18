package com.baseltrack.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Models dq requests data exchanged by the application.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public final class DqRequests {
    private DqRequests() {
    }

        /**
     * Models create file data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CreateFileRequest(
            @NotBlank @Size(max = 255) String originalFileName,
            @NotBlank @Size(max = 64) String checksum) {
    }

        /**
     * Models create rule data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CreateRuleRequest(
            @NotBlank @Size(max = 100) String ruleCode,
            @NotBlank @Size(max = 200) String ruleName,
            @NotBlank @Size(max = 2000) String ruleDefinition) {
    }

        /**
     * Models update rule data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record UpdateRuleRequest(
            @NotBlank @Size(max = 2000) String ruleDefinition,
            @NotBlank @Pattern(regexp = "ACTIVE|INACTIVE") String status) {
    }

        /**
     * Models create run data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CreateRunRequest(
            @NotNull @Positive Long dataQualityFileId,
            @Size(max = 100) String ruleVersion) {
    }

        /**
     * Models create issue data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record CreateIssueRequest(
            @NotNull @Positive Long validationRunId,
            @NotBlank @Size(max = 100) String issueCode,
            @NotBlank @Size(max = 4000) String description,
            @Positive Long assignedUserId) {
    }

        /**
     * Models resolve issue data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record ResolveIssueRequest(@Size(max = 4000) String resolutionNote) {
    }

        /**
     * Models revalidation data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record RevalidationRequest(@NotNull @Positive Long issueId) {
    }
}
