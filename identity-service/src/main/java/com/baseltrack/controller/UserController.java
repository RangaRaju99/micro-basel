package com.baseltrack.controller;
import com.baseltrack.dto.request.*;import com.baseltrack.response.ApiResponse;import com.baseltrack.service.UserService;import com.baseltrack.util.ResponseUtil;import jakarta.validation.Valid;import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;
/**
 * Exposes HTTP endpoints for user operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController @RequestMapping("/api/users") public class UserController{private final UserService service;public UserController(UserService s){service=s;}
 @PostMapping public ResponseEntity<ApiResponse<?>> create(@Valid @RequestBody CreateUserRequest r,@RequestHeader("X-Correlation-Id")String trace){return ResponseUtil.success(new ApiResponse<>(true,"User created","USER_CREATED",service.create(r,trace),null,201,null,null,trace));}
 @PutMapping("/{userId}") public ResponseEntity<ApiResponse<?>> update(@PathVariable Long userId,@Valid @RequestBody UpdateUserRequest r,@RequestHeader("X-Correlation-Id")String trace){return ResponseUtil.ok(new ApiResponse<>(true,"User updated","USER_UPDATED",service.update(userId,r,trace),null,200,null,null,trace));}
 @GetMapping("/{userId}") public ResponseEntity<ApiResponse<?>> get(@PathVariable Long userId,@RequestHeader("X-Correlation-Id")String trace){return ResponseUtil.ok(new ApiResponse<>(true,"User retrieved","USER_RETRIEVED",service.get(userId,trace),null,200,null,null,trace));}
 @GetMapping public ResponseEntity<ApiResponse<?>> list(@RequestParam(required=false)Long roleId,@RequestParam(required=false)Long bankId,@RequestParam(required=false)String status,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="10")int size,@RequestParam(defaultValue="username")String sortBy,@RequestParam(defaultValue="ASC")String sortDirection,@RequestHeader("X-Correlation-Id")String trace){return ResponseUtil.ok(new ApiResponse<>(true,"Users retrieved","USERS_RETRIEVED",service.list(roleId,bankId,status,page,size,sortBy,sortDirection,trace),null,200,null,null,trace));}
 @PatchMapping("/{userId}/activate") public ResponseEntity<ApiResponse<?>> activate(@PathVariable Long userId,@RequestHeader("X-Correlation-Id")String trace){return ResponseUtil.ok(new ApiResponse<>(true,"User activated","USER_ACTIVATED",service.activate(userId,trace),null,200,null,null,trace));}
 @PatchMapping("/{userId}/deactivate") public ResponseEntity<ApiResponse<?>> deactivate(@PathVariable Long userId,@RequestHeader("X-Correlation-Id")String trace){return ResponseUtil.ok(new ApiResponse<>(true,"User deactivated","USER_DEACTIVATED",service.deactivate(userId,trace),null,200,null,null,trace));}
 @PatchMapping("/{userId}/unlock") public ResponseEntity<ApiResponse<?>> unlock(@PathVariable Long userId,@RequestHeader("X-Correlation-Id")String trace){return ResponseUtil.ok(new ApiResponse<>(true,"User unlocked","USER_UNLOCKED",service.unlock(userId,trace),null,200,null,null,trace));}
}
