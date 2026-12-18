package com.baseltrack.controller;

import com.baseltrack.dto.response.CalculationResponses.CalculationDependencyResponse;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.service.CalculationDependencyService;
import com.baseltrack.util.ResponseUtil;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * Exposes HTTP endpoints for calculation dependency operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class CalculationDependencyController {
    private final CalculationDependencyService dependencies;

    public CalculationDependencyController(CalculationDependencyService dependencies) {
        this.dependencies = dependencies;
    }

    @GetMapping("/api/calculations/dependencies")
    @PreAuthorize("hasAuthority('CALCULATION_READ')")
    public ResponseEntity<ApiResponse<CalculationDependencyResponse>> dependencies(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate reportingPeriod) {
        return ResponseUtil.ok(ApiResponse.ok(
                "Calculation dependencies retrieved", null, dependencies.dependencies(reportingPeriod)));
    }
}
