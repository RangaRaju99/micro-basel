package com.baseltrack.service;
import com.baseltrack.dto.request.BankAccessRequest; import com.baseltrack.dto.response.BankAccessResponse;
public interface BankAccessService {BankAccessResponse assign(Long userId,BankAccessRequest request,String traceId);BankAccessResponse replace(Long userId,BankAccessRequest request,String traceId);BankAccessResponse get(Long userId);}
