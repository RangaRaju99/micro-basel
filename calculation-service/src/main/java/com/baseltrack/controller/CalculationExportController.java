package com.baseltrack.controller;

import com.baseltrack.dto.request.CalculationRequests.CalculationExportRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationExportResponse;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.service.CalculationExportService;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes HTTP endpoints for calculation export operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class CalculationExportController {
    private final CalculationExportService exports;

    public CalculationExportController(CalculationExportService exports) {
        this.exports = exports;
    }

    @PostMapping("/api/calculations/export")
    @PreAuthorize("hasAuthority('CALCULATION_EXECUTE')")
    public ResponseEntity<ApiResponse<CalculationExportResponse>> export(
            @Valid @RequestBody CalculationExportRequest request) {
        return ResponseUtil.ok(ApiResponse.ok("Calculation export status retrieved", null, exports.export(request)));
    }
}
