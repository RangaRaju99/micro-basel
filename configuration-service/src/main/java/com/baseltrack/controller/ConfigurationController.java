package com.baseltrack.controller;
import com.baseltrack.dto.request.*;import com.baseltrack.response.ApiResponse;import com.baseltrack.service.ConfigurationService;import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;import jakarta.validation.constraints.*;import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;
/**
 * Exposes HTTP endpoints for configuration operations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController @RequestMapping("/api/configurations")
public class ConfigurationController{private final ConfigurationService service;public ConfigurationController(ConfigurationService s){service=s;}
 @PostMapping public ResponseEntity<ApiResponse<?>>create(@Valid @RequestBody SystemConfigurationRequest r,@RequestHeader(name="X-Correlation-Id",required=false)String trace){return ResponseUtil.success(ApiResponse.ok("Configuration created",trace,service.create(r,trace))); }
 @PutMapping("/{configId}") public ResponseEntity<ApiResponse<?>>update(@PathVariable @Positive Long configId,@Valid @RequestBody SystemConfigurationUpdateRequest r,@RequestHeader(name="X-Correlation-Id",required=false)String trace){return ResponseUtil.ok(ApiResponse.ok("Configuration updated",trace,service.update(configId,r,trace))); }
 @GetMapping("/{configId}") public ResponseEntity<ApiResponse<?>>get(@PathVariable @Positive Long configId){return ResponseUtil.ok(ApiResponse.ok("Configuration retrieved",null,service.get(configId))); }
 @GetMapping public ResponseEntity<ApiResponse<?>>list(@RequestParam(required=false)Long moduleId,@RequestParam(required=false)String status,@RequestParam(defaultValue="0")@Min(0)int page,@RequestParam(defaultValue="20")@Min(1)@Max(100)int size,@RequestParam(defaultValue="configKey")String sortBy,@RequestParam(defaultValue="ASC")String sortDirection){return ResponseUtil.ok(ApiResponse.ok("Configurations retrieved",null,service.list(moduleId,status,page,size,sortBy,sortDirection))); }
 @GetMapping("/key/{configKey}") public ResponseEntity<ApiResponse<?>>getByKey(@PathVariable @Pattern(regexp="[A-Za-z0-9_.-]{1,200}")String configKey){return ResponseUtil.ok(ApiResponse.ok("Configuration retrieved",null,service.getByKey(configKey))); }
 @DeleteMapping("/{configId}") public ResponseEntity<ApiResponse<?>>delete(@PathVariable @Positive Long configId,@RequestHeader(name="X-Correlation-Id",required=false)String trace){service.delete(configId,trace);return ResponseUtil.ok(ApiResponse.ok("Configuration deleted",trace,null));}
 @GetMapping("/dashboard") public ResponseEntity<ApiResponse<?>>dashboard(@RequestParam(required=false)Long moduleId){return ResponseUtil.ok(ApiResponse.ok("Configuration dashboard",null,service.dashboard(moduleId))); }
 @GetMapping("/{configId}/history") public ResponseEntity<ApiResponse<?>>history(@PathVariable @Positive Long configId){return ResponseUtil.ok(ApiResponse.ok("Configuration history",null,service.history(configId))); }
 @GetMapping("/health-check") public ResponseEntity<ApiResponse<?>>health(){return ResponseUtil.ok(ApiResponse.ok("Configuration health",null,service.healthCheck())); }
}
