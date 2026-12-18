package com.baseltrack.controller;
import com.baseltrack.dto.request.ProfileRequest;import com.baseltrack.response.ApiResponse;import com.baseltrack.service.ProfileService;import com.baseltrack.util.ResponseUtil;import jakarta.validation.Valid;import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;
/**
 * Exposes HTTP endpoints for profile operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController @RequestMapping("/api/profile") public class ProfileController{private final ProfileService service;public ProfileController(ProfileService s){service=s;}
 @GetMapping public ResponseEntity<ApiResponse<?>> get(){return ResponseUtil.ok(new ApiResponse<>(true,"Profile retrieved","PROFILE_RETRIEVED",service.get(),null,200,null,null,null));}
 @PutMapping public ResponseEntity<ApiResponse<?>> update(@Valid @RequestBody ProfileRequest r,@RequestHeader("X-Correlation-Id")String t){return ResponseUtil.ok(new ApiResponse<>(true,"Profile updated","PROFILE_UPDATED",service.update(r,t),null,200,null,null,t));}
}
