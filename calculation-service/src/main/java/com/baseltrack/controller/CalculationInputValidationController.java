package com.baseltrack.controller;

import com.baseltrack.dto.request.CalculationRequests.CalculationInputValidationRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationInputValidationResponse;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.service.CalculationInputValidationService;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes HTTP endpoints for calculation input validation operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class CalculationInputValidationController {
    private final CalculationInputValidationService validation;

    public CalculationInputValidationController(CalculationInputValidationService validation) {
        this.validation = validation;
    }

    @PostMapping("/api/calculations/validate-inputs")
    @PreAuthorize("hasAuthority('CALCULATION_EXECUTE')")
    public ResponseEntity<ApiResponse<CalculationInputValidationResponse>> validate(
            @Valid @RequestBody CalculationInputValidationRequest request) {
        return ResponseUtil.ok(ApiResponse.ok("Calculation input eligibility retrieved", null,
                validation.validate(request)));
    }
}
