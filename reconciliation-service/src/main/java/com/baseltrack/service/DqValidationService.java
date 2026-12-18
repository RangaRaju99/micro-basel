package com.baseltrack.service;

import com.baseltrack.dto.request.DqRequests;
import com.baseltrack.dto.response.DqResponses;

/**
 * Defines or coordinates dq validation business operations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface DqValidationService {
    DqResponses.FileEnvelope createFile(DqRequests.CreateFileRequest request, Long bankId, Long actorId);
    DqResponses.FileEnvelope getFile(Long fileId, Long bankId);
    DqResponses.FilesEnvelope listFiles(Long bankId);
    DqResponses.RuleEnvelope createRule(DqRequests.CreateRuleRequest request, Long actorId);
    DqResponses.RuleEnvelope updateRule(Long ruleId, DqRequests.UpdateRuleRequest request, Long actorId);
    DqResponses.RuleEnvelope getRule(Long ruleId);
    DqResponses.RulesEnvelope listRules();
    DqResponses.RunEnvelope executeValidation(DqRequests.CreateRunRequest request, Long bankId, Long actorId);
    DqResponses.RunEnvelope getRun(Long runId, Long bankId);
    DqResponses.ResultsEnvelope listResults(Long bankId);
    DqResponses.FailuresEnvelope listFailures(Long bankId);
    DqResponses.IssueEnvelope createIssue(DqRequests.CreateIssueRequest request, Long bankId, Long actorId);
    DqResponses.IssueEnvelope getIssue(Long issueId, Long bankId);
    DqResponses.IssuesEnvelope listIssues(Long bankId);
    DqResponses.IssueEnvelope resolveIssue(Long issueId, DqRequests.ResolveIssueRequest request, Long bankId, Long actorId);
    DqResponses.RevalidationResponse revalidate(DqRequests.RevalidationRequest request, Long bankId, Long actorId);
    DqResponses.ReadinessResponse reportingReadiness(Long bankId);
    DqResponses.ValidatedRiskInputsResponse validatedRiskInputs(Long bankId);
    DqResponses.DashboardResponse dashboard(Long bankId);
}
