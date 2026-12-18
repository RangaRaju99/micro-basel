package com.baseltrack.service;
import com.baseltrack.dto.request.RoleRequest; import com.baseltrack.dto.response.*;
/**
 * Defines or coordinates role business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface RoleService {RoleResponse create(RoleRequest request,String traceId);RoleResponse update(Long roleId,RoleRequest request,String traceId);RoleResponse get(Long roleId);PageResponse<RoleResponse> list(int page,int size,String sortBy,String direction);void delete(Long roleId,String traceId);}
