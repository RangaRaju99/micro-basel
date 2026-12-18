package com.baseltrack.controller;
import com.baseltrack.response.ApiResponse;import com.baseltrack.service.ReportService;import com.baseltrack.util.ResponseUtil;
import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;
import java.util.*;
/**
 * Exposes HTTP endpoints for report lifecycle operations.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class ReportLifecycleController {
 private final ReportService service;public ReportLifecycleController(ReportService s){service=s;}
 private java.util.List<Long> banks(String ids){if(ids==null||ids.isBlank())return List.of();return Arrays.stream(ids.split(",")).map(String::trim).filter(v->!v.isBlank()).map(Long::valueOf).toList();}
 private ResponseEntity<ApiResponse<?>>invoke(String m,String p,Map<String,String>v,Map<String,Object>b,String ids,String actor,String t){return ResponseUtil.ok(ApiResponse.ok("Operation completed",t,service.execute(m,p,v,b,banks(ids),actor,t)));}
 @PostMapping("/api/reports/generate") public ResponseEntity<ApiResponse<?>>r12(@RequestBody Map<String,Object>b,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("POST","/api/reports/generate",Map.of(),b,ids,actor,t);}
 @PostMapping("/api/reports/{reportId}/regenerate") public ResponseEntity<ApiResponse<?>>r13(@PathVariable String reportId,@RequestBody(required=false)Map<String,Object>b,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("POST","/api/reports/"+reportId+"/regenerate",Map.of("reportId",reportId),b,ids,actor,t);}
 @GetMapping("/api/reports/{reportId}") public ResponseEntity<ApiResponse<?>>r14(@PathVariable String reportId,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("GET","/api/reports/"+reportId,Map.of("reportId",reportId),null,ids,actor,t);}
 @GetMapping("/api/reports") public ResponseEntity<ApiResponse<?>>r15(@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("GET","/api/reports",Map.of(),null,ids,actor,t);}
 @GetMapping("/api/reports/{reportId}/details") public ResponseEntity<ApiResponse<?>>r16(@PathVariable String reportId,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("GET","/api/reports/"+reportId+"/details",Map.of("reportId",reportId),null,ids,actor,t);}
 @PostMapping("/api/reports/{reportId}/approve") public ResponseEntity<ApiResponse<?>>r17(@PathVariable String reportId,@RequestBody(required=false)Map<String,Object>b,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("POST","/api/reports/"+reportId+"/approve",Map.of("reportId",reportId),b,ids,actor,t);}
 @PostMapping("/api/reports/{reportId}/reject") public ResponseEntity<ApiResponse<?>>r18(@PathVariable String reportId,@RequestBody(required=false)Map<String,Object>b,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("POST","/api/reports/"+reportId+"/reject",Map.of("reportId",reportId),b,ids,actor,t);}
 @PostMapping("/api/reports/{reportId}/submit") public ResponseEntity<ApiResponse<?>>r19(@PathVariable String reportId,@RequestBody(required=false)Map<String,Object>b,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("POST","/api/reports/"+reportId+"/submit",Map.of("reportId",reportId),b,ids,actor,t);}
 @PostMapping("/api/reports/{reportId}/export") public ResponseEntity<ApiResponse<?>>r20(@PathVariable String reportId,@RequestBody(required=false)Map<String,Object>b,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("POST","/api/reports/"+reportId+"/export",Map.of("reportId",reportId),b,ids,actor,t);}
 @GetMapping("/api/reports/{reportId}/download") public ResponseEntity<ApiResponse<?>>r21(@PathVariable String reportId,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("GET","/api/reports/"+reportId+"/download",Map.of("reportId",reportId),null,ids,actor,t);}
}
