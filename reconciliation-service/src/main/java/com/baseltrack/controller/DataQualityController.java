package com.baseltrack.controller;

import com.baseltrack.dto.request.DqRequests;
import com.baseltrack.dto.response.DqResponses;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.security.GatewayPrincipal;
import com.baseltrack.security.PrincipalAccess;
import com.baseltrack.service.DqValidationService;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Provides typed, bank-scoped DQ file, validation, issue and readiness endpoints.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class DataQualityController {
    private final DqValidationService dqService;

    public DataQualityController(DqValidationService dqService) {
        this.dqService = dqService;
    }

    @PostMapping("/api/dq/files")
    public ResponseEntity<ApiResponse<DqResponses.FileEnvelope>> createFile(
            @Valid @RequestBody DqRequests.CreateFileRequest request,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok(
                "DQ file recorded", trace, dqService.createFile(
                        request, PrincipalAccess.singleBankId(principal), PrincipalAccess.userId(principal))));
    }

    @GetMapping("/api/dq/files/{fileId}")
    public ResponseEntity<ApiResponse<DqResponses.FileEnvelope>> getFile(
            @PathVariable @Positive Long fileId,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok(
                "DQ file retrieved", trace, dqService.getFile(fileId, PrincipalAccess.singleBankId(principal))));
    }

    @GetMapping("/api/dq/files")
    public ResponseEntity<ApiResponse<DqResponses.FilesEnvelope>> listFiles(
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok(
                "DQ files retrieved", trace, dqService.listFiles(PrincipalAccess.singleBankId(principal))));
    }

    @PostMapping("/api/dq/validation-rules")
    public ResponseEntity<ApiResponse<DqResponses.RuleEnvelope>> createRule(
            @Valid @RequestBody DqRequests.CreateRuleRequest request,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok(
                "Validation rule created", trace, dqService.createRule(request, PrincipalAccess.userId(principal))));
    }

    @PutMapping("/api/dq/validation-rules/{ruleId}")
    public ResponseEntity<ApiResponse<DqResponses.RuleEnvelope>> updateRule(
            @PathVariable @Positive Long ruleId,
            @Valid @RequestBody DqRequests.UpdateRuleRequest request,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok(
                "Validation rule updated", trace, dqService.updateRule(ruleId, request, PrincipalAccess.userId(principal))));
    }

    @GetMapping("/api/dq/validation-rules/{ruleId}")
    public ResponseEntity<ApiResponse<DqResponses.RuleEnvelope>> getRule(
            @PathVariable @Positive Long ruleId,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok("Validation rule retrieved", trace, dqService.getRule(ruleId)));
    }

    @GetMapping("/api/dq/validation-rules")
    public ResponseEntity<ApiResponse<DqResponses.RulesEnvelope>> listRules(
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok("Validation rules retrieved", trace, dqService.listRules()));
    }

    @PostMapping("/api/dq/validation-runs")
    public ResponseEntity<ApiResponse<DqResponses.RunEnvelope>> executeValidation(
            @Valid @RequestBody DqRequests.CreateRunRequest request,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok(
                "Validation run recorded", trace,
                dqService.executeValidation(request, PrincipalAccess.singleBankId(principal), PrincipalAccess.userId(principal))));
    }

    @GetMapping("/api/dq/validation-runs/{runId}")
    public ResponseEntity<ApiResponse<DqResponses.RunEnvelope>> getRun(
            @PathVariable @Positive Long runId,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok(
                "Validation run retrieved", trace, dqService.getRun(runId, PrincipalAccess.singleBankId(principal))));
    }

    @GetMapping("/api/dq/validation-results")
    public ResponseEntity<ApiResponse<DqResponses.ResultsEnvelope>> listResults(
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok(
                "Validation results retrieved", trace, dqService.listResults(PrincipalAccess.singleBankId(principal))));
    }

    @GetMapping("/api/dq/validation-failures")
    public ResponseEntity<ApiResponse<DqResponses.FailuresEnvelope>> listFailures(
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok(
                "Validation failures retrieved", trace, dqService.listFailures(PrincipalAccess.singleBankId(principal))));
    }

    @PostMapping("/api/dq/issues")
    public ResponseEntity<ApiResponse<DqResponses.IssueEnvelope>> createIssue(
            @Valid @RequestBody DqRequests.CreateIssueRequest request,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok(
                "Validation issue created", trace,
                dqService.createIssue(request, PrincipalAccess.singleBankId(principal), PrincipalAccess.userId(principal))));
    }

    @GetMapping("/api/dq/issues/{issueId}")
    public ResponseEntity<ApiResponse<DqResponses.IssueEnvelope>> getIssue(
            @PathVariable @Positive Long issueId,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok(
                "Validation issue retrieved", trace, dqService.getIssue(issueId, PrincipalAccess.singleBankId(principal))));
    }

    @GetMapping("/api/dq/issues")
    public ResponseEntity<ApiResponse<DqResponses.IssuesEnvelope>> listIssues(
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok(
                "Validation issues retrieved", trace, dqService.listIssues(PrincipalAccess.singleBankId(principal))));
    }

    @PostMapping("/api/dq/issues/{issueId}/resolve")
    public ResponseEntity<ApiResponse<DqResponses.IssueEnvelope>> resolveIssue(
            @PathVariable @Positive Long issueId,
            @Valid @RequestBody DqRequests.ResolveIssueRequest request,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok(
                "Validation issue resolved", trace, dqService.resolveIssue(
                        issueId, request, PrincipalAccess.singleBankId(principal), PrincipalAccess.userId(principal))));
    }

    @PostMapping("/api/dq/revalidations")
    public ResponseEntity<ApiResponse<DqResponses.RevalidationResponse>> revalidate(
            @Valid @RequestBody DqRequests.RevalidationRequest request,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok(
                "Issue revalidation queued", trace,
                dqService.revalidate(request, PrincipalAccess.singleBankId(principal), PrincipalAccess.userId(principal))));
    }

    @GetMapping("/api/dq/reporting-readiness")
    public ResponseEntity<ApiResponse<DqResponses.ReadinessResponse>> reportingReadiness(
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok(
                "Reporting readiness retrieved", trace, dqService.reportingReadiness(PrincipalAccess.singleBankId(principal))));
    }

    @GetMapping("/api/dq/validated-risk-inputs")
    public ResponseEntity<ApiResponse<DqResponses.ValidatedRiskInputsResponse>> validatedRiskInputs(
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok(
                "Validated risk input status retrieved", trace, dqService.validatedRiskInputs(PrincipalAccess.singleBankId(principal))));
    }

    @GetMapping("/api/dq/dashboard")
    public ResponseEntity<ApiResponse<DqResponses.DashboardResponse>> dqDashboard(
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok(
                "Data quality dashboard retrieved", trace, dqService.dashboard(PrincipalAccess.singleBankId(principal))));
    }
}
