package com.baseltrack.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

@Component
public class ReportAuthorizationGuard {
    private static final AntPathMatcher PATHS = new AntPathMatcher();

    public boolean isAllowed(String method, String path, Authentication authentication) {
        String permission = requiredPermission(method, path);
        if (permission == null || authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return authentication.getAuthorities().contains(
                new SimpleGrantedAuthority("ROLE_ADMIN"))
                || authentication.getAuthorities().contains(new SimpleGrantedAuthority(permission));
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
