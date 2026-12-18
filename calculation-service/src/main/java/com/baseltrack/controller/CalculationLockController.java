package com.baseltrack.controller;

import com.baseltrack.dto.request.CalculationRequests.CalculationLockRequest;
import com.baseltrack.dto.request.CalculationRequests.CalculationUnlockRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationLockResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationUnlockResponse;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.service.CalculationLockService;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Exposes HTTP endpoints for calculation lock operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class CalculationLockController {
    private final CalculationLockService locks;

    public CalculationLockController(CalculationLockService locks) {
        this.locks = locks;
    }

    @PostMapping("/api/calculations/{calculationId}/lock")
    @PreAuthorize("hasAuthority('CALCULATION_EXECUTE')")
    public ResponseEntity<ApiResponse<CalculationLockResponse>> lock(
            @PathVariable @Positive Long calculationId,
            @Valid @RequestBody CalculationLockRequest request) {
        return ResponseUtil.ok(ApiResponse.ok("Calculation lock outcome retrieved", null,
                locks.lock(calculationId, request)));
    }

    @PostMapping("/api/calculations/{calculationId}/unlock")
    @PreAuthorize("hasAuthority('CALCULATION_EXECUTE')")
    public ResponseEntity<ApiResponse<CalculationUnlockResponse>> unlock(
            @PathVariable @Positive Long calculationId,
            @Valid @RequestBody CalculationUnlockRequest request) {
        return ResponseUtil.ok(ApiResponse.ok("Calculation unlock outcome retrieved", null,
                locks.unlock(calculationId, request)));
    }
}
