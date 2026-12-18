package com.baseltrack.controller;
import com.baseltrack.dto.request.BankAccessRequest;import com.baseltrack.response.ApiResponse;import com.baseltrack.service.BankAccessService;import com.baseltrack.util.ResponseUtil;import jakarta.validation.Valid;import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;
/**
 * Exposes HTTP endpoints for bank access operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController @RequestMapping("/api/users/{userId}/banks") public class BankAccessController{private final BankAccessService service;public BankAccessController(BankAccessService s){service=s;}
 @PostMapping public ResponseEntity<ApiResponse<?>> assign(@PathVariable Long userId,@Valid @RequestBody BankAccessRequest r,@RequestHeader("X-Correlation-Id")String t){return ResponseUtil.success(new ApiResponse<>(true,"Bank access assigned","BANK_ACCESS_ASSIGNED",service.assign(userId,r,t),null,201,null,null,t));}
 @PutMapping public ResponseEntity<ApiResponse<?>> replace(@PathVariable Long userId,@Valid @RequestBody BankAccessRequest r,@RequestHeader("X-Correlation-Id")String t){return ResponseUtil.ok(new ApiResponse<>(true,"Bank access updated","BANK_ACCESS_UPDATED",service.replace(userId,r,t),null,200,null,null,t));}
 @GetMapping public ResponseEntity<ApiResponse<?>> get(@PathVariable Long userId){return ResponseUtil.ok(new ApiResponse<>(true,"Bank access retrieved","BANK_ACCESS_RETRIEVED",service.get(userId),null,200,null,null,null));}
}
