package com.baseltrack.service.impl;

import com.baseltrack.entity.User;
import com.baseltrack.entity.UserSession;
import com.baseltrack.dto.request.EmployeeEligibilityRequest;
import com.baseltrack.mapper.IdentityMapper;
import com.baseltrack.repository.*;
import com.baseltrack.service.AuditService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SessionServiceImplTest {
    @Mock UserSessionRepository sessions;
    @Mock RefreshTokenRepository refreshTokens;
    @Mock UserRepository users;
    @Mock AuditService audit;
    @Mock com.baseltrack.service.AuthorizationContextService authorization;
    @Mock IdentityMapper identityMapper;

    @Test
    void activeSessionForActiveUserIsValid() {
        UUID sessionId = UUID.randomUUID();
        UserSession session = new UserSession();
        session.setSessionId(sessionId);
        session.setUserId(1L);
        session.setExpiresAt(Instant.now().plusSeconds(60));
        session.setStatus("ACTIVE");
        User user = new User();
        user.setId(1L);
        user.setStatus("ACTIVE");
        when(sessions.findBySessionId(sessionId)).thenReturn(Optional.of(session));
        when(users.findById(1L)).thenReturn(Optional.of(user));
        when(authorization.forUser(1L)).thenReturn(
                new com.baseltrack.security.AuthorizationContext(
                        "ADMIN", java.util.List.of("USER_READ"), java.util.List.of("1")));

        assertTrue(new SessionServiceImpl(sessions, refreshTokens, users, audit, authorization, identityMapper)
                .sessionValid(sessionId, "1").valid());
    }

    @Test
    void revokedSessionIsInvalid() {
        UUID sessionId = UUID.randomUUID();
        UserSession session = new UserSession();
        session.setSessionId(sessionId);
        session.setUserId(1L);
        session.setExpiresAt(Instant.now().plusSeconds(60));
        session.setStatus("REVOKED");
        when(sessions.findBySessionId(sessionId)).thenReturn(Optional.of(session));

        assertFalse(new SessionServiceImpl(sessions, refreshTokens, users, audit, authorization, identityMapper)
                .sessionValid(sessionId, "1").valid());
    }

    @Test
    void eligibleEmployeeHasRolePermissionAndBank() {
        User user = new User();
        user.setId(100L);
        user.setUsername("EMP1006");
        user.setStatus("ACTIVE");
        when(users.findByUsername("EMP1006")).thenReturn(Optional.of(user));
        when(authorization.forUser(100L)).thenReturn(
                new com.baseltrack.security.AuthorizationContext(
                        "Risk Analyst",
                        java.util.List.of("CALCULATION_READ", "REPORT_RISK_REVIEW"),
                        java.util.List.of("1")));

        com.baseltrack.dto.response.EmployeeEligibilityResponse result =
                new SessionServiceImpl(sessions, refreshTokens, users, audit, authorization, identityMapper)
                        .employeeEligible(new EmployeeEligibilityRequest(
                                "EMP1006", 1L, "Risk Analyst", "CALCULATION_READ", "Calculation review"));

        org.junit.jupiter.api.Assertions.assertTrue(result.eligible());
        org.junit.jupiter.api.Assertions.assertEquals(100L, result.userId());
    }

    @Test
    void missingEmployeeIsBlocked() {
        when(users.findByUsername("EMP9999")).thenReturn(Optional.empty());

        com.baseltrack.dto.response.EmployeeEligibilityResponse result =
                new SessionServiceImpl(sessions, refreshTokens, users, audit, authorization, identityMapper)
                        .employeeEligible(new EmployeeEligibilityRequest(
                                "EMP9999", 1L, "Risk Analyst", "CALCULATION_READ", "Calculation review"));

        org.junit.jupiter.api.Assertions.assertFalse(result.eligible());
        org.junit.jupiter.api.Assertions.assertEquals("EMPLOYEE_NOT_FOUND", result.reason());
    }
}
