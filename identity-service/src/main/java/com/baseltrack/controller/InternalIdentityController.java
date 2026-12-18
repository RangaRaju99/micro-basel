package com.baseltrack.controller;
import com.baseltrack.dto.request.EmployeeEligibilityRequest;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.service.InternalIdentityService;
import com.baseltrack.util.ResponseUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Hidden;
import java.util.UUID;
/**
 * Exposes HTTP endpoints for internal identity operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController @Hidden public class InternalIdentityController{
 private final InternalIdentityService service;
 public InternalIdentityController(InternalIdentityService s){service=s;}
 @PostMapping("/internal/auth/sessions/validate") public ResponseEntity<ApiResponse<?>> validate(@RequestParam UUID sessionId,@RequestParam String userId){return ResponseUtil.ok(new ApiResponse<>(true,"Session validation completed","SESSION_VALIDATED",service.sessionValid(sessionId,userId),null,200,null,null,null));}
 @PostMapping("/internal/employees/eligibility") public ResponseEntity<ApiResponse<?>> eligible(@RequestBody @jakarta.validation.Valid EmployeeEligibilityRequest request){return ResponseUtil.ok(new ApiResponse<>(true,"Employee eligibility verified","EMPLOYEE_ELIGIBILITY_CHECKED",service.employeeEligible(request),null,200,null,null,null));}
}
