package com.baseltrack.service;
import com.baseltrack.dto.request.BankRequest; import com.baseltrack.dto.response.*;
/**
 * Defines or coordinates bank business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface BankService {PageResponse<BankResponse> list(String status,int page,int size,String sortBy,String direction);BankResponse get(Long bankId);BankResponse create(BankRequest request,String traceId);BankResponse update(Long bankId,BankRequest request,String traceId);}
