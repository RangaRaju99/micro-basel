package com.baseltrack.controller;

import com.baseltrack.dto.request.CalculationRequests.CalculationApprovalRequest;
import com.baseltrack.dto.request.CalculationRequests.CalculationRejectionRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationApprovalResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationRejectionResponse;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.service.CalculationApprovalService;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Exposes HTTP endpoints for calculation approval operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
@Slf4j
public class CalculationApprovalController {
    private final CalculationApprovalService approvals;

    public CalculationApprovalController(CalculationApprovalService approvals) {
        this.approvals = approvals;
    }

    @PostMapping("/api/calculations/{calculationId}/approve")
    @PreAuthorize("hasAuthority('CALCULATION_APPROVE')")
    public ResponseEntity<ApiResponse<CalculationApprovalResponse>> approve(
            @PathVariable @Positive Long calculationId,
            @Valid @RequestBody CalculationApprovalRequest request) {
        log.debug("CALCULATION_APPROVAL_REQUEST calculationId={}", calculationId);
        return ResponseUtil.ok(ApiResponse.ok("Calculation approval outcome retrieved", null,
                approvals.approve(calculationId, request)));
    }

    @PostMapping("/api/calculations/{calculationId}/reject")
    @PreAuthorize("hasAuthority('CALCULATION_APPROVE')")
    public ResponseEntity<ApiResponse<CalculationRejectionResponse>> reject(
            @PathVariable @Positive Long calculationId,
            @Valid @RequestBody CalculationRejectionRequest request) {
        log.debug("CALCULATION_REJECTION_REQUEST calculationId={}", calculationId);
        return ResponseUtil.ok(ApiResponse.ok("Calculation rejection recorded", null,
                approvals.reject(calculationId, request)));
    }
}
