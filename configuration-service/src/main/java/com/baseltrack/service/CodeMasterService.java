package com.baseltrack.service;
import com.baseltrack.dto.request.*; import com.baseltrack.dto.response.*;
public interface CodeMasterService {
 CodeMasterResponse create(CodeMasterRequest request,String traceId);
 CodeMasterResponse update(Long codeId,CodeMasterUpdateRequest request,String traceId);
 CodeMasterResponse get(Long codeId);
 PageResponse<CodeMasterResponse> list(String codeType,String status,int page,int size,String sortBy,String sortDirection);
 void delete(Long codeId,String traceId);
}
