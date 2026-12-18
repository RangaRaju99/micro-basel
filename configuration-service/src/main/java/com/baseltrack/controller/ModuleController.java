package com.baseltrack.controller;
import com.baseltrack.dto.request.*;import com.baseltrack.response.ApiResponse;import com.baseltrack.service.ModuleService;import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;import jakarta.validation.constraints.*;import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;
/**
 * Exposes HTTP endpoints for module operations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController @RequestMapping("/api/modules")
public class ModuleController{private final ModuleService service;public ModuleController(ModuleService s){service=s;}
 @PostMapping public ResponseEntity<ApiResponse<?>>create(@Valid @RequestBody ModuleRequest r,@RequestHeader(name="X-Correlation-Id",required=false)String trace){return ResponseUtil.success(ApiResponse.ok("Module created",trace,service.create(r,trace))); }
 @PutMapping("/{moduleId}") public ResponseEntity<ApiResponse<?>>update(@PathVariable @Positive Long moduleId,@Valid @RequestBody ModuleUpdateRequest r,@RequestHeader(name="X-Correlation-Id",required=false)String trace){return ResponseUtil.ok(ApiResponse.ok("Module updated",trace,service.update(moduleId,r,trace))); }
 @GetMapping("/{moduleId}") public ResponseEntity<ApiResponse<?>>get(@PathVariable @Positive Long moduleId){return ResponseUtil.ok(ApiResponse.ok("Module retrieved",null,service.get(moduleId))); }
 @GetMapping public ResponseEntity<ApiResponse<?>>list(@RequestParam(required=false)String status,@RequestParam(defaultValue="0")@Min(0)int page,@RequestParam(defaultValue="20")@Min(1)@Max(100)int size,@RequestParam(defaultValue="code")String sortBy,@RequestParam(defaultValue="ASC")String sortDirection){return ResponseUtil.ok(ApiResponse.ok("Modules retrieved",null,service.list(status,page,size,sortBy,sortDirection))); }
 @DeleteMapping("/{moduleId}") public ResponseEntity<ApiResponse<?>>delete(@PathVariable @Positive Long moduleId,@RequestHeader(name="X-Correlation-Id",required=false)String trace){service.delete(moduleId,trace);return ResponseUtil.ok(ApiResponse.ok("Module deleted",trace,null));}}
