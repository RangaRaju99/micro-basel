package com.baseltrack.service.impl;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Defines or coordinates report workflow stage business operations.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
final class ReportWorkflowStagePolicy {
    static final String INTERNAL_REGULATORY_GATE = "INTERNAL_REGULATORY_REVIEW_GATE";
    static final String SUBMISSION_EXECUTION = "SUBMISSION_EXECUTION";
    static final String POST_SUBMISSION_REVIEW = "POST_SUBMISSION_REGULATORY_REVIEW";

    private static final List<Stage> STAGES = List.of(
            new Stage("RISK_REVIEW", "Risk Analyst", "REPORT_RISK_REVIEW"),
            new Stage("FINANCE_REVIEW", "Finance Approver", "REPORT_FINANCE_REVIEW"),
            new Stage(INTERNAL_REGULATORY_GATE, null, null),
            new Stage("COMPLIANCE_CLEARANCE", "Compliance Officer", "REPORT_COMPLIANCE_APPROVE"),
            new Stage("MANAGEMENT_APPROVAL", "Senior Manager", "REPORT_MANAGEMENT_APPROVE"),
            new Stage(SUBMISSION_EXECUTION, "Regulatory Reporting Analyst", "REPORT_SUBMIT"),
            new Stage(POST_SUBMISSION_REVIEW, "Regulatory Reviewer", "REPORT_REGULATORY_REVIEW"));

    private static final Map<String, Set<String>> QUERY_CORRECTION_PERMISSIONS = Map.of(
            "Data Operations Analyst", Set.of("SOURCE_SYSTEM_UPDATE", "DATA_FEED_UPDATE", "SUBMISSION_REPROCESS"),
            "Data Quality Analyst", Set.of("DQ_UPDATE", "RECONCILIATION_EXECUTE", "EXCEPTION_CREATE"),
            "Regulatory Reporting Analyst", Set.of("REPORT_REQUEST_UPDATE", "REPORT_GENERATE"),
            "Risk Analyst", Set.of("CALCULATION_EXECUTE"),
            "Finance Approver", Set.of("CALCULATION_APPROVE"),
            "Compliance Officer", Set.of("REPORT_COMPLIANCE_APPROVE"));
    private static final Map<String, String> QUERY_ASSIGNMENT_PERMISSIONS = Map.of(
            "Data Operations Analyst", "SOURCE_SYSTEM_UPDATE",
            "Data Quality Analyst", "DQ_UPDATE",
            "Regulatory Reporting Analyst", "REPORT_REQUEST_UPDATE",
            "Risk Analyst", "CALCULATION_EXECUTE",
            "Finance Approver", "CALCULATION_APPROVE",
            "Compliance Officer", "REPORT_COMPLIANCE_APPROVE");

    private ReportWorkflowStagePolicy() {
    }

    static List<Stage> stages() {
        return STAGES;
    }

    static Stage find(String code) {
        return STAGES.stream()
                .filter(stage -> stage.code().equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown report workflow stage"));
    }

    static Set<String> queryCorrectionPermissions(String role) {
        return QUERY_CORRECTION_PERMISSIONS.getOrDefault(role, Set.of());
    }

    static String queryAssignmentPermission(String role) {
        return QUERY_ASSIGNMENT_PERMISSIONS.get(role);
    }

/**
 * Defines or coordinates stage business operations.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
    record Stage(String code, String requiredRole, String requiredPermission) {
        boolean isSystemGate() {
            return requiredRole == null;
        }
    }
}
