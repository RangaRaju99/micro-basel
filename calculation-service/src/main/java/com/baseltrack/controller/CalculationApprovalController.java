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
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
public class CalculationApprovalController {
    private final CalculationApprovalService approvals;

    public CalculationApprovalController(CalculationApprovalService approvals) {
        this.approvals = approvals;
    }

    @PostMapping("/api/calculations/{calculationId}/approve")
    @PreAuthorize("hasAuthority('CALCULATION_EXECUTE')")
    public ResponseEntity<ApiResponse<CalculationApprovalResponse>> approve(
            @PathVariable @Positive Long calculationId,
            @Valid @RequestBody CalculationApprovalRequest request) {
        return ResponseUtil.ok(ApiResponse.ok("Calculation approval outcome retrieved", null,
                approvals.approve(calculationId, request)));
    }

    @PostMapping("/api/calculations/{calculationId}/reject")
    @PreAuthorize("hasAuthority('CALCULATION_EXECUTE')")
    public ResponseEntity<ApiResponse<CalculationRejectionResponse>> reject(
            @PathVariable @Positive Long calculationId,
            @Valid @RequestBody CalculationRejectionRequest request) {
        return ResponseUtil.ok(ApiResponse.ok("Calculation rejection recorded", null,
                approvals.reject(calculationId, request)));
    }
}
