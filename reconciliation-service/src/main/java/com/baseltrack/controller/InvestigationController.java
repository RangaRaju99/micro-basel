package com.baseltrack.controller;

import com.baseltrack.dto.request.WorkflowRequests;
import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.security.GatewayPrincipal;
import com.baseltrack.security.PrincipalAccess;
import com.baseltrack.service.InvestigationService;
import com.baseltrack.util.PageableRequests;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Owns bank-scoped investigation lifecycle and append-only finding submission.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class InvestigationController {
    private final InvestigationService service;

    public InvestigationController(InvestigationService service) {
        this.service = service;
    }

    @PostMapping("/api/investigations")
    public ResponseEntity<ApiResponse<WorkflowResponses.InvestigationEnvelope>> create(
            @Valid @RequestBody WorkflowRequests.CreateInvestigationRequest request,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok("Investigation created", trace,
                service.create(request, PrincipalAccess.bankIds(principal), PrincipalAccess.userId(principal))));
    }

    @GetMapping("/api/investigations/{caseId}")
    public ResponseEntity<ApiResponse<WorkflowResponses.InvestigationEnvelope>> get(
            @PathVariable @Positive Long caseId,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok("Investigation retrieved", trace,
                service.get(caseId, PrincipalAccess.bankIds(principal))));
    }

    @GetMapping("/api/investigations")
    public ResponseEntity<ApiResponse<WorkflowResponses.InvestigationsEnvelope>> list(
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        Pageable pageable = PageableRequests.of(page, size, sortBy, sortDirection, "id", "createdAt", "status");
        return ResponseUtil.okTyped(ApiResponse.ok("Investigations retrieved", trace,
                service.list(PrincipalAccess.bankIds(principal), status, pageable)));
    }

    @PostMapping("/api/investigations/{caseId}/findings")
    public ResponseEntity<ApiResponse<WorkflowResponses.InvestigationFindingsResponse>> submitFindings(
            @PathVariable @Positive Long caseId,
            @Valid @RequestBody WorkflowRequests.InvestigationFindingsRequest request,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok("Investigation findings submitted", trace,
                service.submitFindings(caseId, request,
                        PrincipalAccess.bankIds(principal), PrincipalAccess.userId(principal))));
    }
}
