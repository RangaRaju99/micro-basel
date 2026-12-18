package com.baseltrack.controller;

import com.baseltrack.dto.response.CalculationResponses.CalculationAuditResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationHistoryResponse;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.service.CalculationHistoryService;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Exposes HTTP endpoints for calculation history operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class CalculationHistoryController {
    private final CalculationHistoryService history;

    public CalculationHistoryController(CalculationHistoryService history) {
        this.history = history;
    }

    @GetMapping("/api/calculations/{calculationId}/audit")
    @PreAuthorize("hasAuthority('CALCULATION_READ')")
    public ResponseEntity<ApiResponse<CalculationAuditResponse>> audit(
            @PathVariable @Positive Long calculationId) {
        return ResponseUtil.ok(ApiResponse.ok("Calculation audit retrieved", null, history.audit(calculationId)));
    }

    @GetMapping("/api/calculations/history")
    @PreAuthorize("hasAuthority('CALCULATION_READ')")
    public ResponseEntity<ApiResponse<CalculationHistoryResponse>> history() {
        return ResponseUtil.ok(ApiResponse.ok("Calculation history retrieved", null, history.history()));
    }
}
