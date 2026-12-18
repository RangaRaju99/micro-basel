package com.baseltrack.controller;

import com.baseltrack.dto.request.GenerateAccessCodeBatchRequest;
import com.baseltrack.dto.request.RevokeAccessCodesRequest;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.entity.AccessCodePurpose;
import com.baseltrack.service.AccessCodeService;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Publishes the RBAC-protected OTP batch administration endpoints.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
@RequestMapping("/api/auth/admin/otp")
public class AccessCodeAdminController {
    private final AccessCodeService service;

    public AccessCodeAdminController(AccessCodeService service) {
        this.service = service;
    }

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<?>> generate(
            @Valid @RequestBody GenerateAccessCodeBatchRequest request,
            @RequestHeader("X-Correlation-Id") String traceId) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new ApiResponse<>(true, "OTP batch generated", "OTP_BATCH_GENERATED",
                        service.generateBatch(request, traceId),
                        null, 200, null, null, traceId));
    }

    @GetMapping("/status/{employeeId}")
    public ResponseEntity<ApiResponse<?>> status(
            @PathVariable String employeeId,
            @RequestParam AccessCodePurpose purpose,
            @RequestHeader("X-Correlation-Id") String traceId) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new ApiResponse<>(true, "OTP status retrieved", "OTP_STATUS_RETRIEVED",
                        service.status(employeeId, purpose),
                        null, 200, null, null, traceId));
    }

    @PostMapping("/revoke")
    public ResponseEntity<ApiResponse<?>> revoke(
            @Valid @RequestBody RevokeAccessCodesRequest request,
            @RequestHeader("X-Correlation-Id") String traceId) {
        int revoked = service.revokeUnused(request, traceId);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new ApiResponse<>(true, "Unused OTPs revoked", "OTP_CODES_REVOKED",
                        revoked, null, 200, null, null, traceId));
    }
}
