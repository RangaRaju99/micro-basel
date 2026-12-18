package com.baseltrack.controller;
import com.baseltrack.response.ApiResponse;import com.baseltrack.service.ReportService;import com.baseltrack.util.ResponseUtil;
import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;
import java.util.*;
/**
 * Exposes HTTP endpoints for report request and template operations.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class ReportRequestAndTemplateController {
 private final ReportService service;public ReportRequestAndTemplateController(ReportService s){service=s;}
 private java.util.List<Long> banks(String ids){if(ids==null||ids.isBlank())return List.of();return Arrays.stream(ids.split(",")).map(String::trim).filter(v->!v.isBlank()).map(Long::valueOf).toList();}
 private ResponseEntity<ApiResponse<?>>invoke(String m,String p,Map<String,String>v,Map<String,Object>b,String ids,String actor,String t){return ResponseUtil.ok(ApiResponse.ok("Operation completed",t,service.execute(m,p,v,b,banks(ids),actor,t)));}
 @PostMapping("/api/report-requests") public ResponseEntity<ApiResponse<?>>r1(@RequestBody Map<String,Object>b,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("POST","/api/report-requests",Map.of(),b,ids,actor,t);}
 @PutMapping("/api/report-requests/{requestId}") public ResponseEntity<ApiResponse<?>>r2(@PathVariable String requestId,@RequestBody Map<String,Object>b,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("PUT","/api/report-requests/"+requestId,Map.of("requestId",requestId),b,ids,actor,t);}
 @GetMapping("/api/report-requests/{requestId}") public ResponseEntity<ApiResponse<?>>r3(@PathVariable String requestId,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("GET","/api/report-requests/"+requestId,Map.of("requestId",requestId),null,ids,actor,t);}
 @GetMapping("/api/report-requests") public ResponseEntity<ApiResponse<?>>r4(@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("GET","/api/report-requests",Map.of(),null,ids,actor,t);}
 @PostMapping("/api/report-requests/{requestId}/cancel") public ResponseEntity<ApiResponse<?>>r5(@PathVariable String requestId,@RequestBody(required=false)Map<String,Object>b,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("POST","/api/report-requests/"+requestId+"/cancel",Map.of("requestId",requestId),b,ids,actor,t);}
 @PostMapping("/api/report-templates") public ResponseEntity<ApiResponse<?>>r6(@RequestBody Map<String,Object>b,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("POST","/api/report-templates",Map.of(),b,ids,actor,t);}
 @PutMapping("/api/report-templates/{templateId}") public ResponseEntity<ApiResponse<?>>r7(@PathVariable String templateId,@RequestBody Map<String,Object>b,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("PUT","/api/report-templates/"+templateId,Map.of("templateId",templateId),b,ids,actor,t);}
 @GetMapping("/api/report-templates/{templateId}") public ResponseEntity<ApiResponse<?>>r8(@PathVariable String templateId,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("GET","/api/report-templates/"+templateId,Map.of("templateId",templateId),null,ids,actor,t);}
 @GetMapping("/api/report-templates") public ResponseEntity<ApiResponse<?>>r9(@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("GET","/api/report-templates",Map.of(),null,ids,actor,t);}
 @PostMapping("/api/report-template-versions") public ResponseEntity<ApiResponse<?>>r10(@RequestBody Map<String,Object>b,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("POST","/api/report-template-versions",Map.of(),b,ids,actor,t);}
 @GetMapping("/api/report-templates/{templateId}/versions") public ResponseEntity<ApiResponse<?>>r11(@PathVariable String templateId,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("GET","/api/report-templates/"+templateId+"/versions",Map.of("templateId",templateId),null,ids,actor,t);}
}
