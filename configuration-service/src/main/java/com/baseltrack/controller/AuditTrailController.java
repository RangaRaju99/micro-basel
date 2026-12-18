package com.baseltrack.controller;
import com.baseltrack.dto.request.*;import com.baseltrack.response.ApiResponse;import com.baseltrack.service.AuditTrailService;import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;import jakarta.validation.constraints.*;import org.springframework.http.ResponseEntity;import org.springframework.security.core.annotation.AuthenticationPrincipal;import org.springframework.web.bind.annotation.*;
import java.time.Instant;
/**
 * Exposes HTTP endpoints for audit trail operations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController @RequestMapping("/api/audit-trails")
public class AuditTrailController{private final AuditTrailService service;public AuditTrailController(AuditTrailService s){service=s;}
 @PostMapping public ResponseEntity<ApiResponse<?>>create(@Valid @RequestBody AuditTrailRequest r,@RequestHeader(name="X-Correlation-Id",required=false)String trace,@RequestHeader(name="X-User-Id",required=false)String actor){Long id=null;try{id=actor==null?null:Long.valueOf(actor);}catch(NumberFormatException ignored){}return ResponseUtil.success(ApiResponse.ok("Audit trail created",trace,service.create(r,id,trace))); }
 @GetMapping("/{auditId}") public ResponseEntity<ApiResponse<?>>get(@PathVariable @Positive Long auditId){return ResponseUtil.ok(ApiResponse.ok("Audit trail retrieved",null,service.get(auditId))); }
 @GetMapping public ResponseEntity<ApiResponse<?>>list(@RequestParam(required=false)Long userId,@RequestParam(required=false)String module,@RequestParam(required=false)String action,@RequestParam(required=false)Instant from,@RequestParam(required=false)Instant to,@RequestParam(defaultValue="0")@Min(0)int page,@RequestParam(defaultValue="20")@Min(1)@Max(100)int size,@RequestParam(defaultValue="createdAt")String sortBy,@RequestParam(defaultValue="DESC")String sortDirection){return ResponseUtil.ok(ApiResponse.ok("Audit trails retrieved",null,service.list(userId,module,action,from,to,page,size,sortBy,sortDirection))); }
 @GetMapping("/users/{userId}") public ResponseEntity<ApiResponse<?>>userActivity(@PathVariable @Positive Long userId,@RequestParam(required=false)Instant from,@RequestParam(required=false)Instant to,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return ResponseUtil.ok(ApiResponse.ok("User activity retrieved",null,service.userActivity(userId,from,to,page,size))); }
 @GetMapping("/modules/{moduleId}") public ResponseEntity<ApiResponse<?>>moduleActivity(@PathVariable @Positive Long moduleId,@RequestParam(required=false)Instant from,@RequestParam(required=false)Instant to,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return ResponseUtil.ok(ApiResponse.ok("Module activity retrieved",null,service.moduleActivity(moduleId,from,to,page,size))); }
 @GetMapping("/entities/{entityName}/{entityId}") public ResponseEntity<ApiResponse<?>>entityActivity(@PathVariable @Pattern(regexp="[A-Za-z0-9_.-]{1,150}")String entityName,@PathVariable @Pattern(regexp="[A-Za-z0-9_.-]{1,150}")String entityId,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return ResponseUtil.ok(ApiResponse.ok("Entity activity retrieved",null,service.entityActivity(entityName,entityId,page,size))); }
 @PostMapping("/export") public ResponseEntity<ApiResponse<?>>export(@Valid @RequestBody AuditExportRequest r,@RequestHeader(name="X-Correlation-Id",required=false)String trace){return ResponseUtil.ok(ApiResponse.ok("Audit export created",trace,service.export(r,trace))); }
 @GetMapping("/dashboard") public ResponseEntity<ApiResponse<?>>dashboard(@RequestParam(required=false)Instant from,@RequestParam(required=false)Instant to){return ResponseUtil.ok(ApiResponse.ok("Audit dashboard",null,service.dashboard(from,to))); }
}
