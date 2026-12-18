package com.baseltrack.service;

import com.baseltrack.dto.request.WorkflowRequests;
import com.baseltrack.dto.response.WorkflowResponses;

import java.util.List;

/** Creates and decides approval cases with bank scope and maker-checker enforcement.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface ApprovalCaseService {
    WorkflowResponses.ApprovalCaseEnvelope create(
            WorkflowRequests.CreateApprovalCaseRequest request, List<Long> bankIds, Long actorId);

    WorkflowResponses.ApprovalCaseEnvelope approve(
            Long approvalId, WorkflowRequests.ApproveCaseRequest request,
            List<Long> bankIds, Long actorId);

    WorkflowResponses.ApprovalCaseEnvelope reject(
            Long approvalId, WorkflowRequests.RejectCaseRequest request,
            List<Long> bankIds, Long actorId);
}
