package com.baseltrack.controller;
import com.baseltrack.dto.request.*;import com.baseltrack.dto.response.*;import com.baseltrack.response.ApiResponse;import com.baseltrack.service.CodeMasterService;import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.web.bind.annotation.*;import org.springframework.web.multipart.MultipartFile;
import java.io.BufferedReader;import java.io.InputStreamReader;import java.nio.charset.StandardCharsets;import java.util.*;
/**
 * Exposes HTTP endpoints for code master operations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController @RequestMapping("/api/code-masters")
public class CodeMasterController {
 private final CodeMasterService service;
 public CodeMasterController(CodeMasterService service){this.service=service;}
 @PostMapping public ResponseEntity<ApiResponse<?>> create(@Valid @RequestBody CodeMasterRequest r,@RequestHeader(name="X-Correlation-Id",required=false)String trace){return ResponseUtil.success(ApiResponse.ok("Code master created",trace,service.create(r,trace))); }
 @PutMapping("/{codeId}") public ResponseEntity<ApiResponse<?>> update(@PathVariable @Positive Long codeId,@Valid @RequestBody CodeMasterUpdateRequest r,@RequestHeader(name="X-Correlation-Id",required=false)String trace){return ResponseUtil.ok(ApiResponse.ok("Code master updated",trace,service.update(codeId,r,trace))); }
 @GetMapping("/{codeId}") public ResponseEntity<ApiResponse<?>> get(@PathVariable @Positive Long codeId){return ResponseUtil.ok(ApiResponse.ok("Code master retrieved",null,service.get(codeId))); }
 @GetMapping public ResponseEntity<ApiResponse<?>> list(@RequestParam(required=false)String codeType,@RequestParam(required=false)String status,@RequestParam(defaultValue="0")@Min(0)int page,@RequestParam(defaultValue="20")@Min(1)@Max(100)int size,@RequestParam(defaultValue="codeType")String sortBy,@RequestParam(defaultValue="ASC")String sortDirection){return ResponseUtil.ok(ApiResponse.ok("Code masters retrieved",null,service.list(codeType,status,page,size,sortBy,sortDirection))); }
 @DeleteMapping("/{codeId}") public ResponseEntity<ApiResponse<?>> delete(@PathVariable @Positive Long codeId,@RequestHeader(name="X-Correlation-Id",required=false)String trace){service.delete(codeId,trace);return ResponseUtil.ok(ApiResponse.ok("Code master deleted",trace,null));}
 @PostMapping("/upload") @PreAuthorize("hasAuthority('CODE_MASTER_UPLOAD')") public ResponseEntity<ApiResponse<?>> upload(@RequestParam("file")MultipartFile file,@RequestHeader(name="X-Correlation-Id",required=false)String trace) throws Exception {
  if(file.isEmpty()||file.getSize()>5_000_000||(!file.getOriginalFilename().toLowerCase(Locale.ROOT).endsWith(".csv")))throw new com.baseltrack.exception.InvalidRequestException("Only a CSV file up to 5 MB is allowed");
  int accepted=0;try(BufferedReader br=new BufferedReader(new InputStreamReader(file.getInputStream(),StandardCharsets.UTF_8))){String line;boolean header=true;while((line=br.readLine())!=null){if(header){header=false;continue;}String[] v=line.split(",",-1);if(v.length<4)continue;String type=sanitize(v[0]),value=sanitize(v[1]),description=sanitize(v[2]),status=sanitize(v[3].trim());if(!Set.of("ACTIVE","INACTIVE").contains(status))continue;service.create(new CodeMasterRequest(type,value,description,status),trace);accepted++;}}return ResponseUtil.ok(ApiResponse.ok("Code masters uploaded",trace,accepted));}
 private String sanitize(String v){String s=v.trim();if(s.startsWith("=")||s.startsWith("+")||s.startsWith("-")||s.startsWith("@"))s="'"+s;if(s.length()>500)s=s.substring(0,500);return s;}
}
