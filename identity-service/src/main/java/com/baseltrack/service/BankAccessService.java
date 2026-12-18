package com.baseltrack.service;
import com.baseltrack.dto.request.BankAccessRequest; import com.baseltrack.dto.response.BankAccessResponse;
/**
 * Defines or coordinates bank access business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface BankAccessService {BankAccessResponse assign(Long userId,BankAccessRequest request,String traceId);BankAccessResponse replace(Long userId,BankAccessRequest request,String traceId);BankAccessResponse get(Long userId);}
