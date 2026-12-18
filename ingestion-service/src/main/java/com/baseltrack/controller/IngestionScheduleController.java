package com.baseltrack.controller;
import com.baseltrack.dto.request.*;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.security.GatewayPrincipal;
import com.baseltrack.service.IngestionService;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
/**
 * Exposes HTTP endpoints for ingestion schedule operations.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
@RequestMapping("/api/ingestion-schedules")
public class IngestionScheduleController {
 private final IngestionService service;
 public IngestionScheduleController(IngestionService s){this.service=s;}
 private java.util.List<Long> banks(GatewayPrincipal p){return p==null?java.util.List.of():p.bankIds().stream().map(Long::valueOf).toList();}
 @PostMapping public ResponseEntity<ApiResponse<?>> create(@Valid @RequestBody IngestionScheduleRequest r,@AuthenticationPrincipal GatewayPrincipal p,@RequestHeader(name="X-Correlation-Id",required=false)String trace){var data=service.createSchedule(r,banks(p),trace);return ResponseUtil.success(ApiResponse.ok("Ingestion schedule created",trace,data));}
 @PutMapping("/{scheduleId}") public ResponseEntity<ApiResponse<?>> update(@PathVariable("scheduleId") @Positive Long id,@Valid @RequestBody IngestionScheduleUpdateRequest r,@AuthenticationPrincipal GatewayPrincipal p,@RequestHeader(name="X-Correlation-Id",required=false)String trace){var data=service.updateSchedule(id,r,banks(p),trace);return ResponseUtil.ok(ApiResponse.ok("Ingestion schedule updated",trace,data));}
 @GetMapping("/{scheduleId}") public ResponseEntity<ApiResponse<?>> get(@PathVariable("scheduleId") @Positive Long id,@AuthenticationPrincipal GatewayPrincipal p){var data=service.getSchedule(id,banks(p));return ResponseUtil.ok(ApiResponse.ok("Ingestion schedule retrieved",null,data));}
 @GetMapping public ResponseEntity<ApiResponse<?>> list(@RequestParam(required=false)Long feedId,@RequestParam(required=false)String status,@RequestParam(defaultValue="0")@Min(0)int page,@RequestParam(defaultValue="20")@Min(1)@Max(100)int size,@RequestParam(defaultValue="id")String sortBy,@RequestParam(defaultValue="ASC")String sortDirection,@AuthenticationPrincipal GatewayPrincipal p){var data=service.listSchedules(feedId,status,page,size,sortBy,sortDirection,banks(p));return ResponseUtil.ok(ApiResponse.ok("Ingestion schedules retrieved",null,data));}
 @PostMapping("/{scheduleId}/execute") public ResponseEntity<ApiResponse<?>> execute(@PathVariable("scheduleId") @Positive Long id,@RequestBody(required=false)java.util.Map<String,Object> body,@AuthenticationPrincipal GatewayPrincipal p,@RequestHeader(name="X-Correlation-Id",required=false)String trace){String remarks=body==null||body.get("executionRemarks")==null?"":body.get("executionRemarks").toString();var data=service.executeSchedule(id,remarks,banks(p),trace);return ResponseUtil.ok(ApiResponse.ok("Schedule execution requested",trace,data));}
 @PatchMapping("/{scheduleId}/pause") public ResponseEntity<ApiResponse<?>> pause(@PathVariable("scheduleId") @Positive Long id,@AuthenticationPrincipal GatewayPrincipal p,@RequestHeader(name="X-Correlation-Id",required=false)String trace){var data=service.pauseSchedule(id,banks(p),trace);return ResponseUtil.ok(ApiResponse.ok("Schedule paused",trace,data));}
 @PatchMapping("/{scheduleId}/resume") public ResponseEntity<ApiResponse<?>> resume(@PathVariable("scheduleId") @Positive Long id,@AuthenticationPrincipal GatewayPrincipal p,@RequestHeader(name="X-Correlation-Id",required=false)String trace){var data=service.resumeSchedule(id,banks(p),trace);return ResponseUtil.ok(ApiResponse.ok("Schedule resumed",trace,data));}
}
