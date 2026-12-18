package com.baseltrack.service;
import com.baseltrack.dto.request.*; import com.baseltrack.dto.response.*;
/**
 * Defines or coordinates module business operations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface ModuleService {
 ModuleResponse create(ModuleRequest request,String traceId);
 ModuleResponse update(Long moduleId,ModuleUpdateRequest request,String traceId);
 ModuleResponse get(Long moduleId);
 PageResponse<ModuleResponse> list(String status,int page,int size,String sortBy,String sortDirection);
 void delete(Long moduleId,String traceId);
}
