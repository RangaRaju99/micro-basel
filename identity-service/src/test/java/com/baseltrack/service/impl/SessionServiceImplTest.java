package com.baseltrack.service.impl;

import com.baseltrack.entity.User;
import com.baseltrack.entity.UserSession;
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
}
