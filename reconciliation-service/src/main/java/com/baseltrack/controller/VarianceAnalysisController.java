package com.baseltrack.controller;

import com.baseltrack.dto.request.WorkflowRequests;
import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.security.GatewayPrincipal;
import com.baseltrack.security.PrincipalAccess;
import com.baseltrack.service.VarianceAnalysisService;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Exposes bank-scoped, typed variance analysis operations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class VarianceAnalysisController {
    private final VarianceAnalysisService service;

    public VarianceAnalysisController(VarianceAnalysisService service) {
        this.service = service;
    }

    @PostMapping("/api/variance-analysis")
    public ResponseEntity<ApiResponse<WorkflowResponses.VarianceEnvelope>> create(
            @Valid @RequestBody WorkflowRequests.CreateVarianceRequest request,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok("Variance analysis recorded", trace,
                service.create(request, PrincipalAccess.bankIds(principal), PrincipalAccess.userId(principal))));
    }

    @GetMapping("/api/variance-analysis/{varianceId}")
    public ResponseEntity<ApiResponse<WorkflowResponses.VarianceEnvelope>> get(
            @PathVariable @Positive Long varianceId,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok("Variance analysis retrieved", trace,
                service.get(varianceId, PrincipalAccess.bankIds(principal))));
    }
}
