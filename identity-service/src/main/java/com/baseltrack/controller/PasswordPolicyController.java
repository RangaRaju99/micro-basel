package com.baseltrack.controller;
import com.baseltrack.dto.request.PasswordPolicyRequest;import com.baseltrack.response.ApiResponse;import com.baseltrack.service.PasswordPolicyService;import com.baseltrack.util.ResponseUtil;import jakarta.validation.Valid;import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;
/**
 * Exposes HTTP endpoints for password policy operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController public class PasswordPolicyController{private final PasswordPolicyService service;public PasswordPolicyController(PasswordPolicyService s){service=s;}
 @GetMapping("/api/password-policy") public ResponseEntity<ApiResponse<?>> get(){return ResponseUtil.ok(new ApiResponse<>(true,"Password policy retrieved","PASSWORD_POLICY_RETRIEVED",service.get(),null,200,null,null,null));}
 @PutMapping("/api/password-policy") public ResponseEntity<ApiResponse<?>> update(@Valid @RequestBody PasswordPolicyRequest r,@RequestHeader("X-Correlation-Id")String t){return ResponseUtil.ok(new ApiResponse<>(true,"Password policy updated","PASSWORD_POLICY_UPDATED",service.update(r,t),null,200,null,null,t));}
 @GetMapping("/api/users/{userId}/password-history") public ResponseEntity<ApiResponse<?>> history(@PathVariable Long userId,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="10")int size){return ResponseUtil.ok(new ApiResponse<>(true,"Password history retrieved","PASSWORD_HISTORY_RETRIEVED",service.history(userId,page,size),null,200,null,null,null));}
}
