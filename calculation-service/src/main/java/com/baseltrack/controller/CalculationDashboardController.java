package com.baseltrack.controller;

import com.baseltrack.dto.response.CalculationResponses.CalculationDashboardResponse;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.service.CalculationDashboardService;
import com.baseltrack.util.ResponseUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes HTTP endpoints for calculation dashboard operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class CalculationDashboardController {
    private final CalculationDashboardService dashboard;

    public CalculationDashboardController(CalculationDashboardService dashboard) {
        this.dashboard = dashboard;
    }

    @GetMapping("/api/calculations/dashboard")
    @PreAuthorize("hasAuthority('CALCULATION_READ')")
    public ResponseEntity<ApiResponse<CalculationDashboardResponse>> dashboard() {
        return ResponseUtil.ok(ApiResponse.ok("Calculation dashboard retrieved", null, dashboard.dashboard()));
    }
}
