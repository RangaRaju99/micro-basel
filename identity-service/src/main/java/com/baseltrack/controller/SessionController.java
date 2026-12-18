package com.baseltrack.controller;
import com.baseltrack.response.ApiResponse;import com.baseltrack.service.SessionService;import com.baseltrack.util.ResponseUtil;import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;
import java.util.UUID;
/**
 * Exposes HTTP endpoints for session operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController @RequestMapping("/api/sessions") public class SessionController{private final SessionService service;public SessionController(SessionService s){service=s;}
 @GetMapping public ResponseEntity<ApiResponse<?>> list(@RequestParam(required=false)Long userId,@RequestParam(required=false)String status,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="10")int size){return ResponseUtil.ok(new ApiResponse<>(true,"Sessions retrieved","SESSIONS_RETRIEVED",service.list(userId,status,page,size),null,200,null,null,null));}
 @GetMapping("/{sessionId}") public ResponseEntity<ApiResponse<?>> get(@PathVariable UUID sessionId){return ResponseUtil.ok(new ApiResponse<>(true,"Session retrieved","SESSION_RETRIEVED",service.get(sessionId),null,200,null,null,null));}
 @PatchMapping("/{sessionId}/terminate") public ResponseEntity<ApiResponse<?>> terminate(@PathVariable UUID sessionId,@RequestHeader("X-Correlation-Id")String t){service.terminate(sessionId,t);return ResponseUtil.ok(new ApiResponse<>(true,"Session terminated","SESSION_TERMINATED",null,null,200,null,null,t));}
}
