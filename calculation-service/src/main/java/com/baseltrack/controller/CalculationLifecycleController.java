package com.baseltrack.controller;

import com.baseltrack.dto.request.CalculationRequests.CancelCalculationRequest;
import com.baseltrack.dto.request.CalculationRequests.RecalculationRequest;
import com.baseltrack.dto.request.CalculationRequests.RetryCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationLifecycleResponse;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.service.CalculationLifecycleService;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Exposes HTTP endpoints for calculation lifecycle operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class CalculationLifecycleController {
    private final CalculationLifecycleService lifecycle;

    public CalculationLifecycleController(CalculationLifecycleService lifecycle) {
        this.lifecycle = lifecycle;
    }

    @PostMapping("/api/calculations/{calculationId}/recalculate")
    @PreAuthorize("hasAuthority('CALCULATION_EXECUTE')")
    public ResponseEntity<ApiResponse<CalculationLifecycleResponse>> recalculate(
            @PathVariable @Positive Long calculationId,
            @Valid @RequestBody(required = false) RecalculationRequest request) {
        return ResponseUtil.ok(ApiResponse.ok("Recalculation outcome retrieved", null,
                lifecycle.recalculate(calculationId, request == null ? new RecalculationRequest(null) : request)));
    }

    @PostMapping("/api/calculations/{calculationId}/cancel")
    @PreAuthorize("hasAuthority('CALCULATION_EXECUTE')")
    public ResponseEntity<ApiResponse<CalculationLifecycleResponse>> cancel(
            @PathVariable @Positive Long calculationId,
            @Valid @RequestBody(required = false) CancelCalculationRequest request) {
        return ResponseUtil.ok(ApiResponse.ok("Cancellation outcome retrieved", null,
                lifecycle.cancel(calculationId, request == null ? new CancelCalculationRequest(null) : request)));
    }

    @PostMapping("/api/calculations/{calculationId}/retry")
    @PreAuthorize("hasAuthority('CALCULATION_EXECUTE')")
    public ResponseEntity<ApiResponse<CalculationLifecycleResponse>> retry(
            @PathVariable @Positive Long calculationId,
            @Valid @RequestBody(required = false) RetryCalculationRequest request) {
        return ResponseUtil.ok(ApiResponse.ok("Retry outcome retrieved", null,
                lifecycle.retry(calculationId, request == null ? new RetryCalculationRequest(null) : request)));
    }
}
