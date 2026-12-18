package com.baseltrack.service;

import com.baseltrack.dto.request.WorkflowRequests;
import com.baseltrack.dto.response.WorkflowResponses;
import org.springframework.data.domain.Pageable;

import java.util.List;

/** Manages bank-scoped investigations and append-only finding history.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface InvestigationService {
    WorkflowResponses.InvestigationEnvelope create(
            WorkflowRequests.CreateInvestigationRequest request, List<Long> bankIds, Long actorId);

    WorkflowResponses.InvestigationEnvelope get(Long caseId, List<Long> bankIds);

    WorkflowResponses.InvestigationsEnvelope list(
            List<Long> bankIds, String status, Pageable pageable);

    WorkflowResponses.InvestigationFindingsResponse submitFindings(
            Long caseId, WorkflowRequests.InvestigationFindingsRequest request,
            List<Long> bankIds, Long actorId);
}
