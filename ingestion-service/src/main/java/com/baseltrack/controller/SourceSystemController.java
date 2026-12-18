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
 * Exposes HTTP endpoints for source system operations.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
@RequestMapping("/api/source-systems")
public class SourceSystemController {
 private final IngestionService service;
 public SourceSystemController(IngestionService s){this.service=s;}
 private java.util.List<Long> banks(GatewayPrincipal p){return p==null?java.util.List.of():p.bankIds().stream().map(Long::valueOf).toList();}
 @PostMapping public ResponseEntity<ApiResponse<?>> create(@Valid @RequestBody SourceSystemRequest r,@AuthenticationPrincipal GatewayPrincipal p,@RequestHeader(name="X-Correlation-Id",required=false)String trace){return ResponseUtil.success(ApiResponse.ok("Source system created",trace,service.createSource(r,banks(p),trace))); }
 @PutMapping("/{sourceSystemId}") public ResponseEntity<ApiResponse<?>> update(@PathVariable("sourceSystemId") @Positive Long id,@Valid @RequestBody SourceSystemUpdateRequest r,@AuthenticationPrincipal GatewayPrincipal p,@RequestHeader(name="X-Correlation-Id",required=false)String trace){return ResponseUtil.ok(ApiResponse.ok("Source system updated",trace,service.updateSource(id,r,banks(p),trace))); }
 @GetMapping("/{sourceSystemId}") public ResponseEntity<ApiResponse<?>> get(@PathVariable("sourceSystemId") @Positive Long id,@AuthenticationPrincipal GatewayPrincipal p){var data=service.getSource(id,banks(p));return ResponseUtil.ok(ApiResponse.ok("Source system retrieved",null,data));}
 @GetMapping public ResponseEntity<ApiResponse<?>> list(@RequestParam(required=false)String status,@RequestParam(required=false)String sourceType,@RequestParam(defaultValue="0")@Min(0)int page,@RequestParam(defaultValue="20")@Min(1)@Max(100)int size,@RequestParam(defaultValue="code")String sortBy,@RequestParam(defaultValue="ASC")String sortDirection){var data=service.listSources(status,sourceType,page,size,sortBy,sortDirection);return ResponseUtil.ok(ApiResponse.ok("Source systems retrieved",null,data));}
 @DeleteMapping("/{sourceSystemId}") public ResponseEntity<ApiResponse<?>> delete(@PathVariable("sourceSystemId") @Positive Long id,@AuthenticationPrincipal GatewayPrincipal p,@RequestHeader(name="X-Correlation-Id",required=false)String trace){service.deleteSource(id,banks(p),trace);return ResponseUtil.ok(ApiResponse.ok("Source system deleted",trace,null));}
 @GetMapping("/{sourceSystemId}/feeds") public ResponseEntity<ApiResponse<?>> feeds(@PathVariable("sourceSystemId") @Positive Long id,@AuthenticationPrincipal GatewayPrincipal p){var data=service.mappedFeeds(id,banks(p));return ResponseUtil.ok(ApiResponse.ok("Mapped feeds retrieved",null,data));}
}
