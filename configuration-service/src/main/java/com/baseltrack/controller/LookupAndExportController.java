package com.baseltrack.controller;
import com.baseltrack.response.ApiResponse;import com.baseltrack.service.ConfigurationService;import com.baseltrack.util.ResponseUtil;
import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;
/**
 * Exposes HTTP endpoints for lookup and export operations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class LookupAndExportController{private final ConfigurationService service;public LookupAndExportController(ConfigurationService s){service=s;}
 @GetMapping("/api/lookups") public ResponseEntity<ApiResponse<?>>lookups(@RequestParam(defaultValue="CODE_MASTER")String lookupType,@RequestParam(required=false)String moduleCode){return ResponseUtil.ok(ApiResponse.ok("Lookups retrieved",null,service.lookups(lookupType,moduleCode))); }
 @GetMapping("/api/code-masters/export") public ResponseEntity<ApiResponse<?>>export(@RequestParam(required=false)String codeType,@RequestParam(required=false)String status){return ResponseUtil.ok(ApiResponse.ok("Code masters export created",null,service.exportCodeMasters(codeType,status))); }}
