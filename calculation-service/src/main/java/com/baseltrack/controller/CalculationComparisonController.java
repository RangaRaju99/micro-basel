package com.baseltrack.controller;

import com.baseltrack.dto.request.CalculationRequests.CompareCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationComparisonResponse;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.service.CalculationComparisonService;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes HTTP endpoints for calculation comparison operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class CalculationComparisonController {
    private final CalculationComparisonService comparison;

    public CalculationComparisonController(CalculationComparisonService comparison) {
        this.comparison = comparison;
    }

    @PostMapping("/api/calculations/compare")
    @PreAuthorize("hasAuthority('CALCULATION_EXECUTE')")
    public ResponseEntity<ApiResponse<CalculationComparisonResponse>> compare(
            @Valid @RequestBody CompareCalculationRequest request) {
        return ResponseUtil.ok(ApiResponse.ok("Calculation comparison retrieved", null, comparison.compare(request)));
    }
}
