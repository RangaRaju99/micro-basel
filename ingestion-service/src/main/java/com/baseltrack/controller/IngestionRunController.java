package com.baseltrack.controller;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.security.GatewayPrincipal;
import com.baseltrack.service.IngestionService;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
/**
 * Exposes HTTP endpoints for ingestion run operations.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class IngestionRunController {
 private final IngestionService service;
 public IngestionRunController(IngestionService s){this.service=s;}
 private java.util.List<Long> banks(GatewayPrincipal p){return p==null?java.util.List.of():p.bankIds().stream().map(Long::valueOf).toList();}
 @GetMapping("/api/ingestion-schedule-runs/{runId}") public ResponseEntity<ApiResponse<?>> get(@PathVariable @Positive Long runId,@AuthenticationPrincipal GatewayPrincipal p){var data=service.getRun(runId,banks(p));return ResponseUtil.ok(ApiResponse.ok("Schedule run retrieved",null,data));}
 @GetMapping("/api/ingestion-schedule-runs") public ResponseEntity<ApiResponse<?>> list(@RequestParam(required=false)Long scheduleId,@RequestParam(required=false)String status,@RequestParam(required=false)Instant fromDate,@RequestParam(required=false)Instant toDate,@RequestParam(defaultValue="0")@Min(0)int page,@RequestParam(defaultValue="20")@Min(1)@Max(100)int size,@RequestParam(defaultValue="id")String sortBy,@RequestParam(defaultValue="DESC")String sortDirection,@AuthenticationPrincipal GatewayPrincipal p){var data=service.listRuns(scheduleId,status,fromDate,toDate,page,size,sortBy,sortDirection,banks(p));return ResponseUtil.ok(ApiResponse.ok("Schedule runs retrieved",null,data));}
 @GetMapping("/api/ingestion/statistics") public ResponseEntity<ApiResponse<?>> statistics(@RequestParam(required=false)Instant fromDate,@RequestParam(required=false)Instant toDate,@AuthenticationPrincipal GatewayPrincipal p){if(fromDate!=null&&toDate!=null&&fromDate.isAfter(toDate))throw new com.baseltrack.exception.InvalidRequestException("fromDate must not be after toDate");var data=service.ingestionStatistics(fromDate,toDate,banks(p));return ResponseUtil.ok(ApiResponse.ok("Ingestion statistics",null,data));}
}
