package com.baseltrack.security;

import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationResult;
import org.springframework.security.authorization.ReactiveAuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.server.authorization.AuthorizationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;

/**
 * Enforces gateway authorization manager security or request-boundary behavior.
 *
 * Module: API Gateway
 *
 * Module Owner(s): Not specified in the provided ownership matrix
 *
 * Responsibilities:
 * - Applies authentication, authorization, trusted-context, or request checks at this boundary.
 */
@Component
public class GatewayAuthorizationManager
        implements ReactiveAuthorizationManager<AuthorizationContext> {
    private static final AntPathMatcher PATHS = new AntPathMatcher();

    @Override
    public Mono<AuthorizationResult> authorize(
            Mono<Authentication> authentication, AuthorizationContext context) {
        String method = context.getExchange().getRequest().getMethod().name();
        String path = context.getExchange().getRequest().getURI().getRawPath();
        Set<String> required = requiredPermissions(method, path);
        if (required.isEmpty()) {
            return Mono.just(new AuthorizationDecision(false));
        }
        return authentication.map(current -> {
            boolean admin = current.getAuthorities().contains(
                    new SimpleGrantedAuthority("ROLE_ADMIN"))
                    && !isStageRestrictedPath(method, path);
            boolean permitted = admin || required.stream().anyMatch(permission ->
                    current.getAuthorities().contains(new SimpleGrantedAuthority(permission)));
            return (AuthorizationResult) new AuthorizationDecision(permitted);
        }).defaultIfEmpty(new AuthorizationDecision(false));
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
        if (matches(method, path, "POST", "/api/auth/admin/otp/generate")
                || matches(method, path, "GET", "/api/auth/admin/otp/status/{employeeId}")
                || matches(method, path, "POST", "/api/auth/admin/otp/revoke")) {
            return "USER_ACCESS_CODE_MANAGE";
        }
        if (matches(method, path, "POST", "/api/auth/logout")) return "SESSION_TERMINATE";
        if (matches(method, path, "POST", "/api/auth/change-password")) return "PASSWORD_CHANGE";

        if (matches(method, path, "POST", "/api/users")) return "USER_CREATE";
        if (matches(method, path, "PUT", "/api/users/{userId}")) return "USER_UPDATE";
        if (matches(method, path, "GET", "/api/users/{userId}")) return "USER_READ";
        if (matches(method, path, "GET", "/api/users")) return "USER_READ";
        if (matches(method, path, "PATCH", "/api/users/{userId}/activate")) return "USER_UPDATE";
        if (matches(method, path, "PATCH", "/api/users/{userId}/deactivate")) return "USER_UPDATE";
        if (matches(method, path, "PATCH", "/api/users/{userId}/unlock")) return "USER_UNLOCK";
        if (matches(method, path, "GET", "/api/users/dashboard")) return "DASHBOARD_READ";

        if (matches(method, path, "POST", "/api/roles")) return "ROLE_CREATE";
        if (matches(method, path, "PUT", "/api/roles/{roleId}")) return "ROLE_UPDATE";
        if (matches(method, path, "GET", "/api/roles/**")) return "ROLE_READ";
        if (matches(method, path, "DELETE", "/api/roles/{roleId}")) return "ROLE_DELETE";

        if (matches(method, path, "POST", "/api/users/{userId}/banks")) return "BANK_ACCESS_UPDATE";
        if (matches(method, path, "PUT", "/api/users/{userId}/banks")) return "BANK_ACCESS_UPDATE";
        if (matches(method, path, "GET", "/api/users/{userId}/banks")) return "BANK_ACCESS_READ";
        if (matches(method, path, "GET", "/api/banks/**")) return "BANK_READ";
        if (matches(method, path, "POST", "/api/banks")) return "BANK_CREATE";
        if (matches(method, path, "PUT", "/api/banks/{bankId}")) return "BANK_UPDATE";

        if (matches(method, path, "GET", "/api/password-policy")) return "PASSWORD_POLICY_READ";
        if (matches(method, path, "PUT", "/api/password-policy")) return "PASSWORD_POLICY_UPDATE";
        if (matches(method, path, "GET", "/api/users/{userId}/password-history")) return "PASSWORD_HISTORY_READ";
        if (matches(method, path, "GET", "/api/sessions/**")) return "SESSION_READ";
        if (matches(method, path, "PATCH", "/api/sessions/{sessionId}/terminate")) return "SESSION_TERMINATE";
        if (matches(method, path, "GET", "/api/profile")) return "PROFILE_READ";
        if (matches(method, path, "PUT", "/api/profile")) return "PROFILE_UPDATE";

        if (matches(method, path, "POST", "/api/code-masters/upload")) return "CODE_MASTER_UPLOAD";
        if (matches(method, path, "POST", "/api/code-masters/**")) return "CODE_MASTER_CREATE";
        if (matches(method, path, "PUT", "/api/code-masters/**")) return "CODE_MASTER_UPDATE";
        if (matches(method, path, "GET", "/api/code-masters/**")) return "CODE_MASTER_READ";
        if (matches(method, path, "DELETE", "/api/code-masters/**")) return "CODE_MASTER_DELETE";
        if (matches(method, path, "POST", "/api/modules/**")) return "MODULE_CREATE";
        if (matches(method, path, "PUT", "/api/modules/**")) return "MODULE_UPDATE";
        if (matches(method, path, "GET", "/api/modules/**")) return "MODULE_READ";
        if (matches(method, path, "DELETE", "/api/modules/**")) return "MODULE_DELETE";
        if (matches(method, path, "POST", "/api/configurations/**")) return "CONFIGURATION_CREATE";
        if (matches(method, path, "PUT", "/api/configurations/**")) return "CONFIGURATION_UPDATE";
        if (matches(method, path, "GET", "/api/configurations/**")) return "CONFIGURATION_READ";
        if (matches(method, path, "DELETE", "/api/configurations/**")) return "CONFIGURATION_DELETE";
        if (matches(method, path, "GET", "/api/lookups/**")) return "LOOKUP_READ";
        if (matches(method, path, "POST", "/api/audit-trails/export")) return "AUDIT_EXPORT";
        if (matches(method, path, "POST", "/api/audit-trails/**")) return "AUDIT_CREATE";
        if (matches(method, path, "GET", "/api/audit-trails/**")) return "AUDIT_READ";

        if (matches(method, path, "POST", "/api/source-systems/**")) return "SOURCE_SYSTEM_CREATE";
        if (matches(method, path, "PUT", "/api/source-systems/**")) return "SOURCE_SYSTEM_UPDATE";
        if (matches(method, path, "GET", "/api/source-systems/{sourceSystemId}/feeds")) return "DATA_FEED_READ";
        if (matches(method, path, "GET", "/api/source-systems/**")) return "SOURCE_SYSTEM_READ";
        if (matches(method, path, "DELETE", "/api/source-systems/**")) return "SOURCE_SYSTEM_DELETE";
        if (matches(method, path, "POST", "/api/data-feeds/**")) return "DATA_FEED_CREATE";
        if (matches(method, path, "PUT", "/api/data-feeds/**")) return "DATA_FEED_UPDATE";
        if (matches(method, path, "GET", "/api/data-feeds/**")) return "DATA_FEED_READ";
        if (matches(method, path, "DELETE", "/api/data-feeds/**")) return "DATA_FEED_DELETE";
        if (matches(method, path, "POST", "/api/ingestion-schedules/{scheduleId}/execute")) return "SCHEDULE_EXECUTE";
        if (matches(method, path, "PATCH", "/api/ingestion-schedules/{scheduleId}/pause")) return "SCHEDULE_PAUSE";
        if (matches(method, path, "PATCH", "/api/ingestion-schedules/{scheduleId}/resume")) return "SCHEDULE_RESUME";
        if (matches(method, path, "POST", "/api/ingestion-schedules/**")) return "INGESTION_SCHEDULE_CREATE";
        if (matches(method, path, "PUT", "/api/ingestion-schedules/**")) return "INGESTION_SCHEDULE_UPDATE";
        if (matches(method, path, "GET", "/api/ingestion-schedules/**")) return "INGESTION_SCHEDULE_READ";
        if (matches(method, path, "PATCH", "/api/ingestion-schedules/**")) return "INGESTION_SCHEDULE_UPDATE";
        if (matches(method, path, "GET", "/api/ingestion-schedule-runs/**")) return "INGESTION_SCHEDULE_READ";
        if (matches(method, path, "POST", "/api/data-submissions/{submissionId}/validate")) return "SUBMISSION_VALIDATE";
        if (matches(method, path, "POST", "/api/data-submissions/{submissionId}/reprocess")) return "SUBMISSION_REPROCESS";
        if (matches(method, path, "POST", "/api/data-submissions/{submissionId}/submit")) return "SUBMISSION_SUBMIT";
        if (matches(method, path, "POST", "/api/data-submissions/{submissionId}/retry")) return "SUBMISSION_RETRY";
        if (matches(method, path, "POST", "/api/data-submissions/{submissionId}/archive")) return "SUBMISSION_ARCHIVE";
        if (matches(method, path, "GET", "/api/data-submissions/{submissionId}/download")) return "SUBMISSION_DOWNLOAD";
        if (matches(method, path, "POST", "/api/data-submissions/**")) return "DATA_SUBMISSION_CREATE";
        if (matches(method, path, "GET", "/api/data-submissions/**")) return "DATA_SUBMISSION_READ";
        if (matches(method, path, "DELETE", "/api/data-submissions/**")) return "DATA_SUBMISSION_DELETE";
        if (matches(method, path, "GET", "/api/ingestion/**")) return "INGESTION_READ";

        if (matches(method, path, "POST", "/api/dq/**")) return "DQ_UPDATE";
        if (matches(method, path, "PUT", "/api/dq/**")) return "DQ_UPDATE";
        if (matches(method, path, "GET", "/api/dq/**")) return "DQ_READ";
        if (matches(method, path, "POST", "/api/reconciliation/**")) return "RECONCILIATION_EXECUTE";
        if (matches(method, path, "GET", "/api/reconciliation/**")) return "RECONCILIATION_READ";
        if (matches(method, path, "POST", "/api/variance-analysis/**")) return "VARIANCE_ANALYSIS_EXECUTE";
        if (matches(method, path, "GET", "/api/variance-analysis/**")) return "VARIANCE_ANALYSIS_READ";
        if (matches(method, path, "GET", "/api/exceptions/**")) return "EXCEPTION_READ";
        if (matches(method, path, "POST", "/api/exceptions/**")) return "EXCEPTION_CREATE";
        if (matches(method, path, "GET", "/api/root-causes/**")) return "ROOT_CAUSE_READ";
        if (matches(method, path, "POST", "/api/investigations/**")) return "INVESTIGATION_UPDATE";
        if (matches(method, path, "GET", "/api/investigations/**")) return "INVESTIGATION_READ";
        if (matches(method, path, "POST", "/api/approval-cases/**")) return "APPROVAL_UPDATE";

        if (matches(method, path, "POST", "/api/calculations/{calculationId}/approve")) return "CALCULATION_APPROVE";
        if (matches(method, path, "POST", "/api/calculations/{calculationId}/reject")) return "CALCULATION_APPROVE";
        if (matches(method, path, "POST", "/api/calculations/**")) return "CALCULATION_EXECUTE";
        if (matches(method, path, "GET", "/api/calculations/**")) return "CALCULATION_READ";

        if (matches(method, path, "POST", "/api/report-requests/{requestId}/cancel")) return "REPORT_REQUEST_CANCEL";
        if (matches(method, path, "POST", "/api/report-requests")) return "REPORT_REQUEST_CREATE";
        if (matches(method, path, "PUT", "/api/report-requests/**")) return "REPORT_REQUEST_UPDATE";
        if (matches(method, path, "GET", "/api/report-requests/**")) return "REPORT_REQUEST_READ";
        if (matches(method, path, "POST", "/api/report-templates/**")) return "REPORT_TEMPLATE_CREATE";
        if (matches(method, path, "PUT", "/api/report-templates/**")) return "REPORT_TEMPLATE_UPDATE";
        if (matches(method, path, "GET", "/api/report-templates/**")) return "REPORT_TEMPLATE_READ";
        if (matches(method, path, "POST", "/api/report-template-versions/**")) return "REPORT_TEMPLATE_CREATE";
        if (matches(method, path, "GET", "/api/report-template-versions/**")) return "REPORT_TEMPLATE_READ";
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
        if (matches(method, path, "POST", "/api/supporting-documents/**")) return "DOCUMENT_CREATE";
        if (matches(method, path, "GET", "/api/supporting-documents/**")) return "DOCUMENT_READ";
        if (matches(method, path, "DELETE", "/api/supporting-documents/**")) return "DOCUMENT_DELETE";
        if (matches(method, path, "POST", "/api/report-template-copies")) return "REPORT_TEMPLATE_CREATE";
        if (matches(method, path, "POST", "/api/workflows")) return "WORKFLOW_CREATE";
        if (matches(method, path, "POST", "/api/workflows/{workflowId}/assign")) return "WORKFLOW_ASSIGN";
        if (matches(method, path, "POST", "/api/workflows/{workflowId}/reassign")) return "WORKFLOW_ASSIGN";
        if (matches(method, path, "POST", "/api/workflows/{workflowId}/approve")) return "WORKFLOW_APPROVE";
        if (matches(method, path, "POST", "/api/workflows/{workflowId}/reject")) return "WORKFLOW_APPROVE";
        if (matches(method, path, "GET", "/api/workflows/**")) return "WORKFLOW_READ";
        if (matches(method, path, "GET", "/api/workflow-stage-masters/**")) return "WORKFLOW_READ";
        if (matches(method, path, "GET", "/api/reporting/dashboard")) return "REPORT_READ";

        if (matches(method, path, "POST", "/api/queries/**")) return "QUERY_UPDATE";
        if (matches(method, path, "PUT", "/api/queries/**")) return "QUERY_UPDATE";
        if (matches(method, path, "GET", "/api/queries/**")) return "QUERY_READ";
        if (matches(method, path, "DELETE", "/api/queries/**")) return "QUERY_DELETE";
        return null;
    }

    private static boolean matches(String method, String path, String expectedMethod, String pattern) {
        return method.equals(expectedMethod) && PATHS.match(pattern, path);
    }
}
