package com.baseltrack.controller;

import com.baseltrack.dto.request.CalculationRequests.CalculationSnapshotRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationSnapshotFileResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationSnapshotResponse;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.service.CalculationSnapshotService;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Hidden;

/**
 * Exposes HTTP endpoints for calculation snapshot operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class CalculationSnapshotController {
    private final CalculationSnapshotService snapshots;

    public CalculationSnapshotController(CalculationSnapshotService snapshots) {
        this.snapshots = snapshots;
    }

    @PostMapping("/api/calculations/snapshot")
    @PreAuthorize("hasAuthority('CALCULATION_EXECUTE')")
    public ResponseEntity<ApiResponse<CalculationSnapshotResponse>> create(
            @Valid @RequestBody CalculationSnapshotRequest request) {
        return ResponseUtil.ok(ApiResponse.ok("Calculation snapshot status retrieved", null,
                snapshots.create(request)));
    }

    @GetMapping("/api/calculations/snapshot/{snapshotId}")
    @PreAuthorize("hasAuthority('CALCULATION_READ')")
    public ResponseEntity<ApiResponse<CalculationSnapshotFileResponse>> get(
            @PathVariable @Positive Long snapshotId) {
        return ResponseUtil.ok(ApiResponse.ok("Calculation snapshot metadata retrieved", null,
                snapshots.get(snapshotId)));
    }

    @GetMapping("/internal/calculation-snapshots/{snapshotId}")
    @Hidden
    @org.springframework.security.access.prepost.PreAuthorize("hasAuthority('CALCULATION_READ')")
    public ResponseEntity<ApiResponse<CalculationSnapshotFileResponse>> getInternal(
            @PathVariable @Positive Long snapshotId) {
        return ResponseUtil.ok(ApiResponse.ok("Calculation snapshot metadata retrieved", null,
                snapshots.get(snapshotId)));
    }
}
