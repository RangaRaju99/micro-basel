package com.baseltrack.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

import java.util.Set;

/**
 * Enforces report authorization security or request-boundary behavior.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Applies authentication, authorization, trusted-context, or request checks at this boundary.
 */
@Component
public class ReportAuthorizationGuard {
    private static final AntPathMatcher PATHS = new AntPathMatcher();

    public boolean isAllowed(String method, String path, Authentication authentication) {
        Set<String> permissions = requiredPermissions(method, path);
        if (permissions.isEmpty() || authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        boolean hasPermission = permissions.stream().anyMatch(permission ->
                authentication.getAuthorities().contains(new SimpleGrantedAuthority(permission)));
        boolean admin = authentication.getAuthorities().contains(
                new SimpleGrantedAuthority("ROLE_ADMIN"))
                && !isStageRestrictedPath(method, path);
        return hasPermission || admin;
    }

    private static Set<String> requiredPermissions(String method, String path) {
        if (matches(method, path, "POST", "/api/workflows/{workflowId}/approve")
                || matches(method, path, "POST", "/api/workflows/{workflowId}/reject")) {
            return Set.of(
                    "REPORT_RISK_REVIEW",
                    "REPORT_FINANCE_REVIEW",
                    "REPORT_COMPLIANCE_APPROVE",
                    "REPORT_MANAGEMENT_APPROVE",
                    "REPORT_REGULATORY_REVIEW");
        }
        if (matches(method, path, "POST", "/api/workflows/{workflowId}/queries")
                || matches(method, path, "POST", "/api/workflows/{workflowId}/queries/{queryId}/accept")
                || matches(method, path, "POST", "/api/workflows/{workflowId}/queries/{queryId}/reopen")) {
            return Set.of("REPORT_REGULATORY_REVIEW");
        }
        if (matches(method, path, "POST", "/api/workflows/{workflowId}/queries/{queryId}/assign")
                || matches(method, path, "POST", "/api/workflows/{workflowId}/queries/{queryId}/resolve")) {
            return Set.of("QUERY_UPDATE");
        }
        if (matches(method, path, "POST", "/api/workflows/{workflowId}/queries/{queryId}/responses")) {
            return Set.of(
                    "SOURCE_SYSTEM_UPDATE", "DATA_FEED_UPDATE", "SUBMISSION_REPROCESS",
                    "DQ_UPDATE", "RECONCILIATION_EXECUTE", "EXCEPTION_CREATE",
                    "REPORT_REQUEST_UPDATE", "REPORT_GENERATE", "CALCULATION_EXECUTE",
                    "CALCULATION_APPROVE", "REPORT_COMPLIANCE_APPROVE");
        }
        String permission = requiredPermission(method, path);
        return permission == null ? Set.of() : Set.of(permission);
    }

    private static boolean isStageRestrictedPath(String method, String path) {
        return matches(method, path, "POST", "/api/workflows/{workflowId}/approve")
                || matches(method, path, "POST", "/api/workflows/{workflowId}/reject")
                || path.matches("/api/workflows/[^/]+/queries(?:/.*)?");
    }

    private static String requiredPermission(String method, String path) {
        if (matches(method, path, "POST", "/api/report-requests/{requestId}/cancel")) return "REPORT_REQUEST_CANCEL";
        if (matches(method, path, "POST", "/api/report-requests")) return "REPORT_REQUEST_CREATE";
        if (matches(method, path, "PUT", "/api/report-requests/{requestId}")) return "REPORT_REQUEST_UPDATE";
        if (matches(method, path, "GET", "/api/report-requests/**")) return "REPORT_REQUEST_READ";

        if (matches(method, path, "POST", "/api/report-templates")) return "REPORT_TEMPLATE_CREATE";
        if (matches(method, path, "PUT", "/api/report-templates/{templateId}")) return "REPORT_TEMPLATE_UPDATE";
        if (matches(method, path, "POST", "/api/report-template-versions")) return "REPORT_TEMPLATE_CREATE";
        if (matches(method, path, "POST", "/api/report-template-copies")) return "REPORT_TEMPLATE_CREATE";
        if (matches(method, path, "GET", "/api/report-template-versions/**")) return "REPORT_TEMPLATE_READ";
        if (matches(method, path, "GET", "/api/report-templates/**")) return "REPORT_TEMPLATE_READ";

        if (matches(method, path, "POST", "/api/reports/generate")) return "REPORT_GENERATE";
        if (matches(method, path, "POST", "/api/reports/{reportId}/regenerate")) return "REPORT_GENERATE";
        if (matches(method, path, "POST", "/api/reports/{reportId}/approve")) return "REPORT_APPROVE";
        if (matches(method, path, "POST", "/api/reports/{reportId}/reject")) return "REPORT_APPROVE";
        if (matches(method, path, "POST", "/api/reports/{reportId}/submit")) return "REPORT_SUBMIT";
        if (matches(method, path, "POST", "/api/reports/{reportId}/export")) return "REPORT_EXPORT";
        if (matches(method, path, "POST", "/api/reports/{reportId}/archive")) return "REPORT_ARCHIVE";
        if (matches(method, path, "POST", "/api/reports/{reportId}/supporting-documents")) return "DOCUMENT_CREATE";
        if (matches(method, path, "GET", "/api/reports/audit")) return "AUDIT_READ";
        if (matches(method, path, "GET", "/api/reports/**")) return "REPORT_READ";
        if (matches(method, path, "GET", "/api/reporting/dashboard")) return "REPORT_READ";

        if (matches(method, path, "POST", "/api/supporting-documents/**")) return "DOCUMENT_CREATE";
        if (matches(method, path, "GET", "/api/supporting-documents/**")) return "DOCUMENT_READ";
        if (matches(method, path, "DELETE", "/api/supporting-documents/**")) return "DOCUMENT_DELETE";

        if (matches(method, path, "POST", "/api/workflows")) return "WORKFLOW_CREATE";
        if (matches(method, path, "POST", "/api/workflows/{workflowId}/assign")) return "WORKFLOW_ASSIGN";
        if (matches(method, path, "POST", "/api/workflows/{workflowId}/reassign")) return "WORKFLOW_ASSIGN";
        if (matches(method, path, "POST", "/api/workflows/{workflowId}/approve")) return "WORKFLOW_APPROVE";
        if (matches(method, path, "POST", "/api/workflows/{workflowId}/reject")) return "WORKFLOW_APPROVE";
        if (matches(method, path, "GET", "/api/workflows/**")) return "WORKFLOW_READ";
        if (matches(method, path, "GET", "/api/workflow-stage-masters/**")) return "WORKFLOW_READ";
        return null;
    }

    private static boolean matches(String method, String path, String expectedMethod, String pattern) {
        return method.equals(expectedMethod) && PATHS.match(pattern, path);
    }
}
