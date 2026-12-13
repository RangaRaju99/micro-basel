package com.baseltrack.security;

import com.baseltrack.service.impl.ReportServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportAuthorizationGuardTest {
    private final ReportAuthorizationGuard guard = new ReportAuthorizationGuard();

    @Test
    void reportActionsRequireTheirDedicatedPermissions() {
        assertPermission("POST", "/api/reports/generate", "REPORT_GENERATE");
        assertPermission("POST", "/api/reports/3/regenerate", "REPORT_GENERATE");
        assertPermission("POST", "/api/reports/3/approve", "REPORT_APPROVE");
        assertPermission("POST", "/api/reports/3/reject", "REPORT_APPROVE");
        assertPermission("POST", "/api/reports/3/submit", "REPORT_SUBMIT");
        assertPermission("POST", "/api/reports/3/export", "REPORT_EXPORT");
        assertPermission("POST", "/api/reports/3/archive", "REPORT_ARCHIVE");
    }

    @Test
    void legacyBroadReportPermissionDoesNotAuthorizeUpdates() {
        var authentication = authentication("REPORT_UPDATE");

        assertFalse(guard.isAllowed("POST", "/api/reports/generate", authentication));
        assertFalse(guard.isAllowed("POST", "/api/reports/3/approve", authentication));
        assertFalse(guard.isAllowed("POST", "/api/reports/3/submit", authentication));
        assertFalse(guard.isAllowed("POST", "/api/reports/3/export", authentication));
        assertFalse(guard.isAllowed("POST", "/api/reports/3/archive", authentication));
    }

    @Test
    void separatesWorkflowAndRequestActionsAndDeniesUnknownPaths() {
        assertTrue(guard.isAllowed("POST", "/api/workflows/3/assign", authentication("WORKFLOW_ASSIGN")));
        assertFalse(guard.isAllowed("POST", "/api/workflows/3/approve", authentication("WORKFLOW_ASSIGN")));
        assertTrue(guard.isAllowed("POST", "/api/workflows/3/approve", authentication("REPORT_RISK_REVIEW")));
        assertFalse(guard.isAllowed("POST", "/api/workflows/3/approve", authentication("WORKFLOW_APPROVE")));
        assertFalse(guard.isAllowed("POST", "/api/workflows/3/approve", authentication("ROLE_ADMIN")));
        assertTrue(guard.isAllowed("POST", "/api/workflows/3/queries", authentication("REPORT_REGULATORY_REVIEW")));
        assertTrue(guard.isAllowed("POST", "/api/workflows/3/queries/9/resolve", authentication("QUERY_UPDATE")));
        assertFalse(guard.isAllowed("POST", "/api/workflows/3/queries/9/resolve", authentication("ROLE_ADMIN")));
        assertTrue(guard.isAllowed("POST", "/api/report-requests/3/cancel", authentication("REPORT_REQUEST_CANCEL")));
        assertFalse(guard.isAllowed("POST", "/api/reports/unmapped/action", authentication("ROLE_ADMIN")));
    }

    @Test
    void reportingDispatcherUsesTheMethodSecurityGuard() {
        var execute = Arrays.stream(ReportServiceImpl.class.getDeclaredMethods())
                .filter(method -> method.getName().equals("execute"))
                .findFirst()
                .orElseThrow();

        assertEquals("@reportAuthorizationGuard.isAllowed(#p0, #p1, authentication)",
                execute.getAnnotation(PreAuthorize.class).value());
    }

    private void assertPermission(String method, String path, String permission) {
        assertTrue(guard.isAllowed(method, path, authentication(permission)), path + " should require " + permission);
        assertFalse(guard.isAllowed(method, path, authentication("REPORT_UPDATE")),
                path + " must not accept the legacy broad permission");
    }

    private UsernamePasswordAuthenticationToken authentication(String... authorities) {
        return new UsernamePasswordAuthenticationToken(
                "alice", null, Arrays.stream(authorities).map(SimpleGrantedAuthority::new).toList());
    }
}
