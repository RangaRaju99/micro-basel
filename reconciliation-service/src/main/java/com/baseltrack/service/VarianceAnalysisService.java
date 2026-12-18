package com.baseltrack.service;

import com.baseltrack.dto.request.WorkflowRequests;
import com.baseltrack.dto.response.WorkflowResponses;

import java.util.List;

/** Bank-scoped variance analysis operations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface VarianceAnalysisService {
    WorkflowResponses.VarianceEnvelope create(
            WorkflowRequests.CreateVarianceRequest request, List<Long> bankIds, Long actorId);

    WorkflowResponses.VarianceEnvelope get(Long varianceId, List<Long> bankIds);
}
