package com.baseltrack.controller;

import com.baseltrack.dto.request.WorkflowRequests;
import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.security.GatewayPrincipal;
import com.baseltrack.security.PrincipalAccess;
import com.baseltrack.service.ApprovalCaseService;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Provides distinct approval creation, approval and rejection operations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class ApprovalCaseController {
    private final ApprovalCaseService service;

    public ApprovalCaseController(ApprovalCaseService service) {
        this.service = service;
    }

    @PostMapping("/api/approval-cases")
    public ResponseEntity<ApiResponse<WorkflowResponses.ApprovalCaseEnvelope>> create(
            @Valid @RequestBody WorkflowRequests.CreateApprovalCaseRequest request,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok("Approval case created", trace,
                service.create(request, PrincipalAccess.bankIds(principal), PrincipalAccess.userId(principal))));
    }

    @PostMapping("/api/approval-cases/{approvalId}/approve")
    public ResponseEntity<ApiResponse<WorkflowResponses.ApprovalCaseEnvelope>> approve(
            @PathVariable @Positive Long approvalId,
            @Valid @RequestBody WorkflowRequests.ApproveCaseRequest request,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok("Approval case approved", trace,
                service.approve(approvalId, request, PrincipalAccess.bankIds(principal), PrincipalAccess.userId(principal))));
    }

    @PostMapping("/api/approval-cases/{approvalId}/reject")
    public ResponseEntity<ApiResponse<WorkflowResponses.ApprovalCaseEnvelope>> reject(
            @PathVariable @Positive Long approvalId,
            @Valid @RequestBody WorkflowRequests.RejectCaseRequest request,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok("Approval case rejected", trace,
                service.reject(approvalId, request, PrincipalAccess.bankIds(principal), PrincipalAccess.userId(principal))));
    }
}
