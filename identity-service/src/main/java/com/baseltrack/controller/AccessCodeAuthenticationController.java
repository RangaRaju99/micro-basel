package com.baseltrack.controller;

import com.baseltrack.dto.request.AccessCodeLoginRequest;
import com.baseltrack.dto.request.VerifyPasswordResetOtpRequest;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.service.AccessCodeService;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Publishes public OTP login and reset-verification endpoints.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
@RequestMapping("/api/auth")
public class AccessCodeAuthenticationController {
    private final AccessCodeService service;

    public AccessCodeAuthenticationController(AccessCodeService service) {
        this.service = service;
    }

    @PostMapping("/login/otp")
    public ResponseEntity<ApiResponse<?>> login(
            @Valid @RequestBody AccessCodeLoginRequest request,
            @RequestHeader("X-Correlation-Id") String traceId) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new ApiResponse<>(true, "Login successful", "LOGIN_SUCCESS",
                        service.login(request, traceId), null, 200, null, null, traceId));
    }

    @PostMapping("/forgot-password/verify")
    public ResponseEntity<ApiResponse<?>> verifyPasswordResetOtp(
            @Valid @RequestBody VerifyPasswordResetOtpRequest request,
            @RequestHeader("X-Correlation-Id") String traceId) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new ApiResponse<>(true, "Password reset authorization created",
                        "PASSWORD_RESET_OTP_VERIFIED",
                        service.verifyPasswordResetOtp(request, traceId),
                        null, 200, null, null, traceId));
    }
}
