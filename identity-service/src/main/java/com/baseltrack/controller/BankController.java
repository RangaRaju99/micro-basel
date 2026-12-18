package com.baseltrack.controller;
import com.baseltrack.dto.request.BankRequest;import com.baseltrack.response.ApiResponse;import com.baseltrack.service.BankService;import com.baseltrack.util.ResponseUtil;import jakarta.validation.Valid;import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;
/**
 * Exposes HTTP endpoints for bank operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController @RequestMapping("/api/banks") public class BankController{private final BankService service;public BankController(BankService s){service=s;}
 @GetMapping public ResponseEntity<ApiResponse<?>> list(@RequestParam(required=false)String status,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="10")int size,@RequestParam(defaultValue="name")String sortBy,@RequestParam(defaultValue="ASC")String sortDirection){return ResponseUtil.ok(new ApiResponse<>(true,"Banks retrieved","BANKS_RETRIEVED",service.list(status,page,size,sortBy,sortDirection),null,200,null,null,null));}
 @GetMapping("/{bankId}") public ResponseEntity<ApiResponse<?>> get(@PathVariable Long bankId){return ResponseUtil.ok(new ApiResponse<>(true,"Bank retrieved","BANK_RETRIEVED",service.get(bankId),null,200,null,null,null));}
 @PostMapping public ResponseEntity<ApiResponse<?>> create(@Valid @RequestBody BankRequest r,@RequestHeader("X-Correlation-Id")String t){return ResponseUtil.success(new ApiResponse<>(true,"Bank created","BANK_CREATED",service.create(r,t),null,201,null,null,t));}
 @PutMapping("/{bankId}") public ResponseEntity<ApiResponse<?>> update(@PathVariable Long bankId,@Valid @RequestBody BankRequest r,@RequestHeader("X-Correlation-Id")String t){return ResponseUtil.ok(new ApiResponse<>(true,"Bank updated","BANK_UPDATED",service.update(bankId,r,t),null,200,null,null,t));}
}
