package com.baseltrack.controller;

import com.baseltrack.dto.response.CalculationResponses.*;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.service.CalculationSummaryService;
import com.baseltrack.util.ResponseUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes HTTP endpoints for calculation summary operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class CalculationSummaryController {
    private final CalculationSummaryService summaries;

    public CalculationSummaryController(CalculationSummaryService summaries) {
        this.summaries = summaries;
    }

    @GetMapping("/api/calculations/rwa/summary")
    @PreAuthorize("hasAuthority('CALCULATION_READ')")
    public ResponseEntity<ApiResponse<RwaSummaryResponse>> rwaSummary() {
        return ResponseUtil.ok(ApiResponse.ok("RWA summary retrieved", null, summaries.rwaSummary()));
    }

    @GetMapping("/api/calculations/rwa/exposures")
    @PreAuthorize("hasAuthority('CALCULATION_READ')")
    public ResponseEntity<ApiResponse<RwaExposureListResponse>> rwaExposures() {
        return ResponseUtil.ok(ApiResponse.ok("RWA exposures retrieved", null, summaries.rwaExposures()));
    }

    @GetMapping("/api/calculations/capital/summary")
    @PreAuthorize("hasAuthority('CALCULATION_READ')")
    public ResponseEntity<ApiResponse<CapitalSummaryResponse>> capitalSummary() {
        return ResponseUtil.ok(ApiResponse.ok("Capital summary retrieved", null, summaries.capitalSummary()));
    }

    @GetMapping("/api/calculations/liquidity/summary")
    @PreAuthorize("hasAuthority('CALCULATION_READ')")
    public ResponseEntity<ApiResponse<LiquiditySummaryResponse>> liquiditySummary() {
        return ResponseUtil.ok(ApiResponse.ok("Liquidity summary retrieved", null, summaries.liquiditySummary()));
    }

    @GetMapping("/api/calculations/leverage/summary")
    @PreAuthorize("hasAuthority('CALCULATION_READ')")
    public ResponseEntity<ApiResponse<LeverageSummaryResponse>> leverageSummary() {
        return ResponseUtil.ok(ApiResponse.ok("Leverage summary retrieved", null, summaries.leverageSummary()));
    }
}
