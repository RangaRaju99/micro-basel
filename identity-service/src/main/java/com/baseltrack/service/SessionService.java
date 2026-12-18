package com.baseltrack.service;
import com.baseltrack.dto.response.*;
import java.util.UUID;
/**
 * Defines or coordinates session business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface SessionService {PageResponse<SessionResponse> list(Long userId,String status,int page,int size);SessionResponse get(UUID sessionId);void terminate(UUID sessionId,String traceId);}
