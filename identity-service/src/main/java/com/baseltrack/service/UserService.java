package com.baseltrack.service;
import com.baseltrack.dto.request.*; import com.baseltrack.dto.response.*;
/**
 * Defines or coordinates user business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface UserService {
 UserResponse create(CreateUserRequest request,String traceId);
 UserResponse update(Long userId,UpdateUserRequest request,String traceId);
 UserResponse get(Long userId,String traceId);
 PageResponse<UserResponse> list(Long roleId,Long bankId,String status,int page,int size,String sortBy,String direction,String traceId);
 UserResponse activate(Long userId,String traceId);
 UserResponse deactivate(Long userId,String traceId);
 UserResponse unlock(Long userId,String traceId);
}
