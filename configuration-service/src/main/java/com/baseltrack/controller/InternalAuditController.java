package com.baseltrack.controller;
import com.baseltrack.dto.request.AuditTrailRequest;import com.baseltrack.response.ApiResponse;import com.baseltrack.service.InternalAuditService;import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Hidden;
/**
 * Exposes HTTP endpoints for internal audit operations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController @RequestMapping("/internal/audit") @Hidden
public class InternalAuditController{private final InternalAuditService service;public InternalAuditController(InternalAuditService s){service=s;}
 @PostMapping("/events/{eventId}") public ResponseEntity<ApiResponse<?>>accept(@PathVariable String eventId,@Valid @RequestBody AuditTrailRequest r,@RequestHeader(name="X-Caller-Service",required=true)String source,@RequestHeader(name="X-User-Id",required=false)String actor,@RequestHeader(name="X-Correlation-Id",required=false)String trace){Long id=null;try{id=actor==null?null:Long.valueOf(actor);}catch(NumberFormatException ignored){}return ResponseUtil.success(ApiResponse.ok("Internal audit event accepted",trace,service.accept(eventId,r,source,id,trace))); }}
