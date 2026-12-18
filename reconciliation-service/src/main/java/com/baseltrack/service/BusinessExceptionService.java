package com.baseltrack.service;

import com.baseltrack.dto.request.WorkflowRequests;
import com.baseltrack.dto.response.WorkflowResponses;
import org.springframework.data.domain.Pageable;

import java.util.List;

/** Persists and retrieves bank-owned regulatory business exceptions.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface BusinessExceptionService {
    WorkflowResponses.BusinessExceptionEnvelope create(
            WorkflowRequests.CreateBusinessExceptionRequest request, Long bankId, Long actorId);

    WorkflowResponses.BusinessExceptionEnvelope get(Long exceptionId, List<Long> bankIds);

    WorkflowResponses.BusinessExceptionsEnvelope list(
            List<Long> bankIds, String status, Pageable pageable);
}
