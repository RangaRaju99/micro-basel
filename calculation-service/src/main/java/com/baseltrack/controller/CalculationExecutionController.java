package com.baseltrack.controller;

import com.baseltrack.dto.request.CalculationRequests.CapitalCalculationRequest;
import com.baseltrack.dto.request.CalculationRequests.FullCalculationRequest;
import com.baseltrack.dto.request.CalculationRequests.LeverageCalculationRequest;
import com.baseltrack.dto.request.CalculationRequests.LiquidityCalculationRequest;
import com.baseltrack.dto.request.CalculationRequests.RwaCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.*;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.service.*;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Exposes HTTP endpoints for calculation execution operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class CalculationExecutionController {
    private final RwaCalculationService rwa;
    private final CapitalCalculationService capital;
    private final LiquidityCalculationService liquidity;
    private final LeverageCalculationService leverage;
    private final CalculationExecutionService execution;

    public CalculationExecutionController(
            RwaCalculationService rwa,
            CapitalCalculationService capital,
            LiquidityCalculationService liquidity,
            LeverageCalculationService leverage,
            CalculationExecutionService execution) {
        this.rwa = rwa;
        this.capital = capital;
        this.liquidity = liquidity;
        this.leverage = leverage;
        this.execution = execution;
    }

    @PostMapping("/api/calculations/rwa")
    @PreAuthorize("hasAuthority('CALCULATION_EXECUTE')")
    public ResponseEntity<ApiResponse<RwaCalculationResponse>> rwa(
            @Valid @RequestBody RwaCalculationRequest request) {
        return ResponseUtil.ok(ApiResponse.ok("RWA execution status retrieved", null, rwa.execute(request)));
    }

    @PostMapping("/api/calculations/capital")
    @PreAuthorize("hasAuthority('CALCULATION_EXECUTE')")
    public ResponseEntity<ApiResponse<CapitalCalculationResponse>> capital(
            @Valid @RequestBody CapitalCalculationRequest request) {
        return ResponseUtil.ok(ApiResponse.ok("Capital execution status retrieved", null, capital.execute(request)));
    }

    @PostMapping("/api/calculations/liquidity")
    @PreAuthorize("hasAuthority('CALCULATION_EXECUTE')")
    public ResponseEntity<ApiResponse<LiquidityCalculationResponse>> liquidity(
            @Valid @RequestBody LiquidityCalculationRequest request) {
        return ResponseUtil.ok(ApiResponse.ok("Liquidity execution status retrieved", null, liquidity.execute(request)));
    }

    @PostMapping("/api/calculations/leverage")
    @PreAuthorize("hasAuthority('CALCULATION_EXECUTE')")
    public ResponseEntity<ApiResponse<LeverageCalculationResponse>> leverage(
            @Valid @RequestBody LeverageCalculationRequest request) {
        return ResponseUtil.ok(ApiResponse.ok("Leverage execution status retrieved", null, leverage.execute(request)));
    }

    @PostMapping("/api/calculations/execute")
    @PreAuthorize("hasAuthority('CALCULATION_EXECUTE')")
    public ResponseEntity<ApiResponse<CalculationExecutionResponse>> execute(
            @Valid @RequestBody FullCalculationRequest request) {
        return ResponseUtil.ok(ApiResponse.ok("Calculation batch outcome retrieved", null, execution.executeFull(request)));
    }
}
