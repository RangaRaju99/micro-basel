package com.baseltrack.controller;

import com.baseltrack.dto.request.WorkflowRequests;
import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.security.GatewayPrincipal;
import com.baseltrack.security.PrincipalAccess;
import com.baseltrack.service.ReconciliationService;
import com.baseltrack.util.PageableRequests;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/** Exposes typed reconciliation run execution and bank-scoped lookup operations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class ReconciliationController {
    private final ReconciliationService service;

    public ReconciliationController(ReconciliationService service) {
        this.service = service;
    }

    @PostMapping("/api/reconciliation")
    public ResponseEntity<ApiResponse<WorkflowResponses.ReconciliationEnvelope>> execute(
            @Valid @RequestBody WorkflowRequests.ExecuteReconciliationRequest request,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok("Reconciliation execution recorded", trace,
                service.execute(request, PrincipalAccess.bankIds(principal), PrincipalAccess.userId(principal))));
    }

    @GetMapping("/api/reconciliation/{reconciliationId}")
    public ResponseEntity<ApiResponse<WorkflowResponses.ReconciliationEnvelope>> get(
            @PathVariable @Positive Long reconciliationId,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok("Reconciliation retrieved", trace,
                service.getRun(reconciliationId, PrincipalAccess.bankIds(principal))));
    }

    @GetMapping("/api/reconciliation")
    public ResponseEntity<ApiResponse<WorkflowResponses.ReconciliationsEnvelope>> list(
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate reportingPeriod,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        Pageable pageable = PageableRequests.of(
                page, size, sortBy, sortDirection, "id", "reportingPeriod", "status");
        return ResponseUtil.okTyped(ApiResponse.ok("Reconciliations retrieved", trace,
                service.listRuns(PrincipalAccess.bankIds(principal), status, reportingPeriod, pageable)));
    }
}
