package com.baseltrack.service;
import com.baseltrack.dto.request.PasswordPolicyRequest; import com.baseltrack.dto.response.*;
/**
 * Defines or coordinates password policy business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface PasswordPolicyService {PasswordPolicyResponse get();PasswordPolicyResponse update(PasswordPolicyRequest request,String traceId);PageResponse<PasswordHistoryResponse> history(Long userId,int page,int size);}
