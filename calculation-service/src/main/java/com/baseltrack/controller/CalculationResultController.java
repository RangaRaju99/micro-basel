package com.baseltrack.controller;

import com.baseltrack.dto.response.CalculationResponses.CalculationDetailsResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationListResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationStatusResponse;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.service.CalculationResultService;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * Exposes HTTP endpoints for calculation result operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
@Validated
public class CalculationResultController {
    private final CalculationResultService results;

    public CalculationResultController(CalculationResultService results) {
        this.results = results;
    }

    @GetMapping("/api/calculations/{calculationId}")
    @PreAuthorize("hasAuthority('CALCULATION_READ')")
    public ResponseEntity<ApiResponse<CalculationDetailsResponse>> get(
            @PathVariable @Positive Long calculationId) {
        return ResponseUtil.ok(ApiResponse.ok("Calculation retrieved", null, results.get(calculationId)));
    }

    @GetMapping("/api/calculations")
    @PreAuthorize("hasAuthority('CALCULATION_READ')")
    public ResponseEntity<ApiResponse<CalculationListResponse>> list(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate reportingPeriod,
            @RequestParam(required = false) String calculationType,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(200) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection) {
        return ResponseUtil.ok(ApiResponse.ok(
                "Calculations retrieved",
                null,
                results.list(reportingPeriod, calculationType, status, page, size, sortBy, sortDirection)));
    }

    @GetMapping("/api/calculations/{calculationId}/status")
    @PreAuthorize("hasAuthority('CALCULATION_READ')")
    public ResponseEntity<ApiResponse<CalculationStatusResponse>> status(
            @PathVariable @Positive Long calculationId) {
        return ResponseUtil.ok(ApiResponse.ok("Calculation status retrieved", null, results.status(calculationId)));
    }
}
