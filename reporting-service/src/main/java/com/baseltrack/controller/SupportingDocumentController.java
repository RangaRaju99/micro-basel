package com.baseltrack.controller;
import com.baseltrack.response.ApiResponse;import com.baseltrack.service.ReportService;import com.baseltrack.util.ResponseUtil;
import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;
import java.util.*;
/**
 * Exposes HTTP endpoints for supporting document operations.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class SupportingDocumentController {
 private final ReportService service;public SupportingDocumentController(ReportService s){service=s;}
 private java.util.List<Long> banks(String ids){if(ids==null||ids.isBlank())return List.of();return Arrays.stream(ids.split(",")).map(String::trim).filter(v->!v.isBlank()).map(Long::valueOf).toList();}
 private ResponseEntity<ApiResponse<?>>invoke(String m,String p,Map<String,String>v,Map<String,Object>b,String ids,String actor,String t){return ResponseUtil.ok(ApiResponse.ok("Operation completed",t,service.execute(m,p,v,b,banks(ids),actor,t)));}
 @PostMapping("/api/reports/{reportId}/supporting-documents") public ResponseEntity<ApiResponse<?>>r22(@PathVariable String reportId,@RequestBody Map<String,Object>b,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("POST","/api/reports/"+reportId+"/supporting-documents",Map.of("reportId",reportId),b,ids,actor,t);}
 @GetMapping("/api/supporting-documents/{documentId}") public ResponseEntity<ApiResponse<?>>r23(@PathVariable String documentId,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("GET","/api/supporting-documents/"+documentId,Map.of("documentId",documentId),null,ids,actor,t);}
 @GetMapping("/api/supporting-documents/{documentId}/download") public ResponseEntity<ApiResponse<?>>r24(@PathVariable String documentId,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("GET","/api/supporting-documents/"+documentId+"/download",Map.of("documentId",documentId),null,ids,actor,t);}
 @DeleteMapping("/api/supporting-documents/{documentId}") public ResponseEntity<ApiResponse<?>>r25(@PathVariable String documentId,@RequestHeader(value="X-Bank-Ids",required=false)String ids,@RequestHeader(value="X-User-Id",required=false)String actor,@RequestHeader(value="X-Correlation-Id",required=false)String t){return invoke("DELETE","/api/supporting-documents/"+documentId,Map.of("documentId",documentId),null,ids,actor,t);}
}
