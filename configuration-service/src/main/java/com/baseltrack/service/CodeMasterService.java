package com.baseltrack.service;
import com.baseltrack.dto.request.*; import com.baseltrack.dto.response.*;
/**
 * Defines or coordinates code master business operations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface CodeMasterService {
 CodeMasterResponse create(CodeMasterRequest request,String traceId);
 CodeMasterResponse update(Long codeId,CodeMasterUpdateRequest request,String traceId);
 CodeMasterResponse get(Long codeId);
 PageResponse<CodeMasterResponse> list(String codeType,String status,int page,int size,String sortBy,String sortDirection);
 void delete(Long codeId,String traceId);
}
