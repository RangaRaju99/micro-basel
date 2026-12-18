package com.baseltrack.controller;

import com.baseltrack.dto.response.CalculationResponses.FailedCalculationsResponse;
import com.baseltrack.dto.response.CalculationResponses.ProcessingStatisticsResponse;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.service.CalculationFailedResultService;
import com.baseltrack.service.CalculationStatisticsService;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * Exposes HTTP endpoints for calculation statistics operations.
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
public class CalculationStatisticsController {
    private final CalculationStatisticsService statistics;
    private final CalculationFailedResultService failed;

    public CalculationStatisticsController(
            CalculationStatisticsService statistics,
            CalculationFailedResultService failed) {
        this.statistics = statistics;
        this.failed = failed;
    }

    @GetMapping("/api/calculations/statistics")
    @PreAuthorize("hasAuthority('CALCULATION_READ')")
    public ResponseEntity<ApiResponse<ProcessingStatisticsResponse>> statistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseUtil.ok(ApiResponse.ok(
                "Calculation statistics retrieved", null, statistics.statistics(fromDate, toDate)));
    }

    @GetMapping("/api/calculations/failed")
    @PreAuthorize("hasAuthority('CALCULATION_READ')")
    public ResponseEntity<ApiResponse<FailedCalculationsResponse>> failed(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(200) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection) {
        return ResponseUtil.ok(ApiResponse.ok(
                "Failed calculations retrieved", null, failed.failed(page, size, sortBy, sortDirection)));
    }
}
