package com.baseltrack.service;
import com.baseltrack.dto.request.PasswordPolicyRequest; import com.baseltrack.dto.response.*;
public interface PasswordPolicyService {PasswordPolicyResponse get();PasswordPolicyResponse update(PasswordPolicyRequest request,String traceId);PageResponse<PasswordHistoryResponse> history(Long userId,int page,int size);}
