package com.baseltrack.service;
import com.baseltrack.dto.request.BankRequest; import com.baseltrack.dto.response.*;
public interface BankService {PageResponse<BankResponse> list(String status,int page,int size,String sortBy,String direction);BankResponse get(Long bankId);BankResponse create(BankRequest request,String traceId);BankResponse update(Long bankId,BankRequest request,String traceId);}
