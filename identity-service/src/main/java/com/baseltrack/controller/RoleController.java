package com.baseltrack.controller;
import com.baseltrack.dto.request.RoleRequest;import com.baseltrack.response.ApiResponse;import com.baseltrack.service.RoleService;import com.baseltrack.util.ResponseUtil;import jakarta.validation.Valid;import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;
/**
 * Exposes HTTP endpoints for role operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController @RequestMapping("/api/roles") public class RoleController{private final RoleService service;public RoleController(RoleService s){service=s;}
 @PostMapping public ResponseEntity<ApiResponse<?>> create(@Valid @RequestBody RoleRequest r,@RequestHeader("X-Correlation-Id")String t){return ResponseUtil.success(new ApiResponse<>(true,"Role created","ROLE_CREATED",service.create(r,t),null,201,null,null,t));}
 @PutMapping("/{roleId}") public ResponseEntity<ApiResponse<?>> update(@PathVariable Long roleId,@Valid @RequestBody RoleRequest r,@RequestHeader("X-Correlation-Id")String t){return ResponseUtil.ok(new ApiResponse<>(true,"Role updated","ROLE_UPDATED",service.update(roleId,r,t),null,200,null,null,t));}
 @GetMapping("/{roleId}") public ResponseEntity<ApiResponse<?>> get(@PathVariable Long roleId){return ResponseUtil.ok(new ApiResponse<>(true,"Role retrieved","ROLE_RETRIEVED",service.get(roleId),null,200,null,null,null));}
 @GetMapping public ResponseEntity<ApiResponse<?>> list(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="10")int size,@RequestParam(defaultValue="name")String sortBy,@RequestParam(defaultValue="ASC")String sortDirection){return ResponseUtil.ok(new ApiResponse<>(true,"Roles retrieved","ROLES_RETRIEVED",service.list(page,size,sortBy,sortDirection),null,200,null,null,null));}
 @DeleteMapping("/{roleId}") public ResponseEntity<ApiResponse<?>> delete(@PathVariable Long roleId,@RequestHeader("X-Correlation-Id")String t){service.delete(roleId,t);return ResponseUtil.ok(new ApiResponse<>(true,"Role deleted","ROLE_DELETED",null,null,200,null,null,t));}
}
