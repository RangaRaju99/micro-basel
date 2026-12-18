package com.baseltrack.controller;
import com.baseltrack.response.ApiResponse;import com.baseltrack.service.UserDashboardService;import com.baseltrack.util.ResponseUtil;import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;
/**
 * Exposes HTTP endpoints for user dashboard operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController @RequestMapping("/api/users/dashboard") public class UserDashboardController{private final UserDashboardService service;public UserDashboardController(UserDashboardService s){service=s;}@GetMapping public ResponseEntity<ApiResponse<?>> get(@RequestParam(required=false)Long bankId){return ResponseUtil.ok(new ApiResponse<>(true,"Dashboard retrieved","USER_DASHBOARD_RETRIEVED",service.get(bankId),null,200,null,null,null));}}
