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
import java.time.LocalDate;
/**
 * Exposes HTTP endpoints for data feed operations.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
@RequestMapping("/api/data-feeds")
public class DataFeedController {
 private final IngestionService service;
 public DataFeedController(IngestionService s){this.service=s;}
 private java.util.List<Long> banks(GatewayPrincipal p){return p==null?java.util.List.of():p.bankIds().stream().map(Long::valueOf).toList();}
 @PostMapping public ResponseEntity<ApiResponse<?>> create(@Valid @RequestBody DataFeedRequest r,@AuthenticationPrincipal GatewayPrincipal p,@RequestHeader(name="X-Correlation-Id",required=false)String trace){return ResponseUtil.success(ApiResponse.ok("Data feed created",trace,service.createFeed(r,banks(p),trace))); }
 @PutMapping("/{feedId}") public ResponseEntity<ApiResponse<?>> update(@PathVariable("feedId") @Positive Long id,@Valid @RequestBody DataFeedUpdateRequest r,@AuthenticationPrincipal GatewayPrincipal p,@RequestHeader(name="X-Correlation-Id",required=false)String trace){var data=service.updateFeed(id,r,banks(p),trace);return ResponseUtil.ok(ApiResponse.ok("Data feed updated",trace,data));}
 @GetMapping("/{feedId}") public ResponseEntity<ApiResponse<?>> get(@PathVariable("feedId") @Positive Long id,@AuthenticationPrincipal GatewayPrincipal p){var data=service.getFeed(id,banks(p));return ResponseUtil.ok(ApiResponse.ok("Data feed retrieved",null,data));}
 @GetMapping public ResponseEntity<ApiResponse<?>> list(@RequestParam(required=false)Long sourceSystemId,@RequestParam(required=false)String status,@RequestParam(defaultValue="0")@Min(0)int page,@RequestParam(defaultValue="20")@Min(1)@Max(100)int size,@RequestParam(defaultValue="code")String sortBy,@RequestParam(defaultValue="ASC")String sortDirection){var data=service.listFeeds(sourceSystemId,status,page,size,sortBy,sortDirection);return ResponseUtil.ok(ApiResponse.ok("Data feeds retrieved",null,data));}
 @DeleteMapping("/{feedId}") public ResponseEntity<ApiResponse<?>> delete(@PathVariable("feedId") @Positive Long id,@AuthenticationPrincipal GatewayPrincipal p,@RequestHeader(name="X-Correlation-Id",required=false)String trace){service.deleteFeed(id,banks(p),trace);return ResponseUtil.ok(ApiResponse.ok("Data feed deleted",trace,null));}
 @GetMapping("/dashboard") public ResponseEntity<ApiResponse<?>> dashboard(@RequestParam(required=false)LocalDate reportingPeriod,@AuthenticationPrincipal GatewayPrincipal p){var data=service.feedDashboard(reportingPeriod,banks(p));return ResponseUtil.ok(ApiResponse.ok("Feed monitoring dashboard",null,data));}
}
