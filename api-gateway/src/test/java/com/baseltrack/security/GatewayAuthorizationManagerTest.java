package com.baseltrack.security;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.server.authorization.AuthorizationContext;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GatewayAuthorizationManagerTest {
    private final GatewayAuthorizationManager manager = new GatewayAuthorizationManager();

    @Test
    void grantsRequiredPermission() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.method(HttpMethod.GET, "/api/users/1"));
        var authentication = new UsernamePasswordAuthenticationToken(
                "alice", null, List.of(new SimpleGrantedAuthority("USER_READ")));

        boolean granted = manager.authorize(Mono.just(authentication),
                new AuthorizationContext(exchange)).block().isGranted();

        assertTrue(granted);
    }

    @Test
    void otpManagementRequiresDedicatedPermission() {
        assertPermissionRequired("POST", "/api/auth/admin/otp/generate",
                "USER_ACCESS_CODE_MANAGE", "USER_UPDATE");
        assertPermissionRequired("GET", "/api/auth/admin/otp/status/EMP1001",
                "USER_ACCESS_CODE_MANAGE", "USER_READ");
        assertPermissionRequired("POST", "/api/auth/admin/otp/revoke",
                "USER_ACCESS_CODE_MANAGE", "USER_UPDATE");
    }

    @Test
    void deniesMissingPermission() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.method(HttpMethod.POST, "/api/users"));
        var authentication = new UsernamePasswordAuthenticationToken(
                "alice", null, List.of(new SimpleGrantedAuthority("USER_READ")));

        boolean granted = manager.authorize(Mono.just(authentication),
                new AuthorizationContext(exchange)).block().isGranted();

        assertFalse(granted);
    }

    @Test
    void deniesUnknownProtectedRoute() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.method(HttpMethod.GET, "/api/unmapped"));
        var authentication = new UsernamePasswordAuthenticationToken(
                "admin", null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        boolean granted = manager.authorize(Mono.just(authentication),
                new AuthorizationContext(exchange)).block().isGranted();

        assertFalse(granted);
    }

    @Test
    void requiresOperationSpecificPermissionsForSensitiveActions() {
        assertPermissionRequired("POST", "/api/code-masters/upload", "CODE_MASTER_UPLOAD", "CODE_MASTER_CREATE");
        assertPermissionRequired("POST", "/api/audit-trails/export", "AUDIT_EXPORT", "AUDIT_CREATE");
        assertPermissionRequired("POST", "/api/ingestion-schedules/3/execute", "SCHEDULE_EXECUTE",
                "INGESTION_SCHEDULE_CREATE");
        assertPermissionRequired("PATCH", "/api/ingestion-schedules/3/pause", "SCHEDULE_PAUSE",
                "INGESTION_SCHEDULE_UPDATE");
        assertPermissionRequired("PATCH", "/api/ingestion-schedules/3/resume", "SCHEDULE_RESUME",
                "INGESTION_SCHEDULE_UPDATE");
        assertPermissionRequired("GET", "/api/ingestion-schedule-runs/3", "INGESTION_SCHEDULE_READ",
                "USER_READ");
        assertPermissionRequired("GET", "/api/source-systems/3/feeds", "DATA_FEED_READ",
                "SOURCE_SYSTEM_READ");
        assertPermissionRequired("GET", "/api/ingestion/statistics", "INGESTION_READ",
                "DATA_SUBMISSION_READ");
        assertPermissionRequired("POST", "/api/data-submissions/3/validate", "SUBMISSION_VALIDATE",
                "DATA_SUBMISSION_CREATE");
        assertPermissionRequired("POST", "/api/data-submissions/3/reprocess", "SUBMISSION_REPROCESS",
                "DATA_SUBMISSION_CREATE");
        assertPermissionRequired("POST", "/api/data-submissions/3/submit", "SUBMISSION_SUBMIT",
                "DATA_SUBMISSION_CREATE");
        assertPermissionRequired("POST", "/api/data-submissions/3/retry", "SUBMISSION_RETRY",
                "DATA_SUBMISSION_CREATE");
        assertPermissionRequired("POST", "/api/data-submissions/3/archive", "SUBMISSION_ARCHIVE",
                "DATA_SUBMISSION_CREATE");
        assertPermissionRequired("GET", "/api/data-submissions/3/download", "SUBMISSION_DOWNLOAD",
                "DATA_SUBMISSION_READ");
        assertPermissionRequired("POST", "/api/calculations/3/approve", "CALCULATION_APPROVE",
                "CALCULATION_EXECUTE");
        assertPermissionRequired("POST", "/api/calculations/3/reject", "CALCULATION_APPROVE",
                "CALCULATION_EXECUTE");
        assertPermissionRequired("POST", "/api/reports/generate", "REPORT_GENERATE", "REPORT_UPDATE");
        assertPermissionRequired("POST", "/api/reports/3/approve", "REPORT_APPROVE", "REPORT_UPDATE");
        assertPermissionRequired("POST", "/api/reports/3/submit", "REPORT_SUBMIT", "REPORT_UPDATE");
        assertPermissionRequired("POST", "/api/reports/3/export", "REPORT_EXPORT", "REPORT_UPDATE");
        assertPermissionRequired("POST", "/api/reports/3/archive", "REPORT_ARCHIVE", "REPORT_UPDATE");
        assertPermissionRequired("POST", "/api/workflows/3/assign", "WORKFLOW_ASSIGN", "WORKFLOW_UPDATE");
        assertPermissionRequired("POST", "/api/workflows/3/assign", "WORKFLOW_ASSIGN", "WORKFLOW_UPDATE");
        assertPermissionRequired("POST", "/api/report-requests/3/cancel", "REPORT_REQUEST_CANCEL",
                "REPORT_REQUEST_CREATE");
        assertPermissionRequired("POST", "/api/reports/3/supporting-documents", "DOCUMENT_CREATE",
                "REPORT_UPDATE");
    }

    @Test
    void workflowStageActionsRequireStagePermissionsEvenForAdmins() {
        assertPermissionAccepted("POST", "/api/workflows/3/approve", "REPORT_RISK_REVIEW");
        assertPermissionAccepted("POST", "/api/workflows/3/approve", "REPORT_FINANCE_REVIEW");
        assertPermissionAccepted("POST", "/api/workflows/3/approve", "REPORT_COMPLIANCE_APPROVE");
        assertPermissionAccepted("POST", "/api/workflows/3/approve", "REPORT_MANAGEMENT_APPROVE");
        assertPermissionAccepted("POST", "/api/workflows/3/approve", "REPORT_REGULATORY_REVIEW");
        assertPermissionAccepted("POST", "/api/workflows/3/queries", "REPORT_REGULATORY_REVIEW");
        assertPermissionAccepted("POST", "/api/workflows/3/queries/9/resolve", "QUERY_UPDATE");
        assertPermissionAccepted("POST", "/api/workflows/3/queries/9/responses", "DQ_UPDATE");
        assertPermissionDenied("POST", "/api/workflows/3/approve", "WORKFLOW_APPROVE");
        assertPermissionDenied("POST", "/api/workflows/3/approve", "ROLE_ADMIN");
        assertPermissionDenied("POST", "/api/workflows/3/queries/9/resolve", "ROLE_ADMIN");
    }

    private void assertPermissionAccepted(String method, String path, String permission) {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.method(HttpMethod.valueOf(method), path));
        var authentication = new UsernamePasswordAuthenticationToken(
                "alice", null, List.of(new SimpleGrantedAuthority(permission)));
        assertTrue(manager.authorize(Mono.just(authentication), new AuthorizationContext(exchange))
                .block().isGranted(), method + " " + path + " should allow " + permission);
    }

    private void assertPermissionDenied(String method, String path, String authority) {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.method(HttpMethod.valueOf(method), path));
        var authentication = new UsernamePasswordAuthenticationToken(
                "alice", null, List.of(new SimpleGrantedAuthority(authority)));
        assertFalse(manager.authorize(Mono.just(authentication), new AuthorizationContext(exchange))
                .block().isGranted(), method + " " + path + " must deny " + authority);
    }

    private void assertPermissionRequired(
            String method, String path, String requiredPermission, String broadPermission) {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.method(HttpMethod.valueOf(method), path));

        var authorized = new UsernamePasswordAuthenticationToken(
                "alice", null, List.of(new SimpleGrantedAuthority(requiredPermission)));
        var broadOnly = new UsernamePasswordAuthenticationToken(
                "alice", null, List.of(new SimpleGrantedAuthority(broadPermission)));

        assertTrue(manager.authorize(Mono.just(authorized), new AuthorizationContext(exchange))
                .block().isGranted(), method + " " + path + " should require " + requiredPermission);
        assertFalse(manager.authorize(Mono.just(broadOnly), new AuthorizationContext(exchange))
                .block().isGranted(), method + " " + path + " should not accept " + broadPermission);
    }
}
