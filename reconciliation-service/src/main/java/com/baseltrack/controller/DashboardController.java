package com.baseltrack.controller;

import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.security.GatewayPrincipal;
import com.baseltrack.security.PrincipalAccess;
import com.baseltrack.service.ExceptionDashboardService;
import com.baseltrack.service.ReconciliationDashboardService;
import com.baseltrack.util.ResponseUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/** Exposes repository-aggregated dashboards after validating trusted bank scope.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class DashboardController {
    private final ReconciliationDashboardService reconciliation;
    private final ExceptionDashboardService exceptions;

    public DashboardController(
            ReconciliationDashboardService reconciliation, ExceptionDashboardService exceptions) {
        this.reconciliation = reconciliation;
        this.exceptions = exceptions;
    }

    @GetMapping("/api/reconciliation/dashboard")
    public ResponseEntity<ApiResponse<WorkflowResponses.ReconciliationDashboardResponse>> reconciliation(
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok("Reconciliation dashboard retrieved", trace,
                reconciliation.get(PrincipalAccess.bankIds(principal))));
    }

    @GetMapping("/api/exceptions/dashboard")
    public ResponseEntity<ApiResponse<WorkflowResponses.ExceptionDashboardResponse>> exceptions(
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok("Exception dashboard retrieved", trace,
                exceptions.get(PrincipalAccess.bankIds(principal))));
    }
}
