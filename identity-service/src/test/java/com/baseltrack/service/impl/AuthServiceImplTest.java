package com.baseltrack.service.impl;

import com.baseltrack.dto.request.LoginRequest;
import com.baseltrack.dto.request.ForgotPasswordRequest;
import com.baseltrack.entity.*;
import com.baseltrack.exception.InvalidCredentialsException;
import com.baseltrack.exception.InvalidRefreshTokenException;
import com.baseltrack.exception.ServiceUnavailableException;
import com.baseltrack.repository.*;
import com.baseltrack.security.AuthorizationContext;
import com.baseltrack.security.JwtTokenService;
import com.baseltrack.service.*;
import com.baseltrack.util.TokenHasher;
import com.baseltrack.dto.request.RefreshTokenRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {
    @Mock UserRepository users;
    @Mock PasswordPolicyRepository policies;
    @Mock PasswordHistoryRepository history;
    @Mock UserSessionRepository sessions;
    @Mock RefreshTokenRepository refreshTokens;
    @Mock PasswordResetTokenRepository resetTokens;
    @Mock AuthorizationContextService authorization;
    @Mock JwtTokenService jwt;
    @Mock PasswordEncoder encoder;
    @Mock AuthenticationAttemptService attempts;
    @Mock AuditService audit;
    @Mock EmailService emailService;
    private AuthServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AuthServiceImpl(users, policies, history, sessions, refreshTokens,
                resetTokens, authorization, jwt, encoder, attempts, audit, emailService,
                "https://example.test/reset-password", 604800000L,
                900000L, 28800000L);
    }

    @Test
    void loginWithValidCredentialsCreatesSessionAndTokens() {
        User user = user();
        PasswordPolicy policy = policy();
        when(users.findByUsername("alice")).thenReturn(Optional.of(user));
        when(encoder.matches("Password1!", user.getPasswordHash())).thenReturn(true);
        when(policies.findById(1L)).thenReturn(Optional.of(policy));
        when(authorization.forUser(1L)).thenReturn(
                new AuthorizationContext("ADMIN", List.of("USER_READ"), List.of("1")));
        when(jwt.createAccessToken(any(), any(), any(), any(), any(), any())).thenReturn("access");
        when(sessions.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(refreshTokens.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.login(new LoginRequest("alice", "Password1!"), "trace-1");

        assertEquals("access", response.accessToken());
        assertNotNull(response.refreshToken());
        assertEquals("alice", response.username());
        verify(attempts).succeeded(user);
        verify(audit).record(1L, "LOGIN_SUCCESS", "USER", "1", "trace-1");
    }

    @Test
    void loginWithInvalidPasswordPersistsFailureAndRejects() {
        User user = user();
        when(users.findByUsername("alice")).thenReturn(Optional.of(user));
        when(encoder.matches("bad", user.getPasswordHash())).thenReturn(false);

        assertThrows(InvalidCredentialsException.class,
                () -> service.login(new LoginRequest("alice", "bad"), "trace-2"));

        verify(attempts).failed(user);
        verifyNoInteractions(sessions);
    }

    @Test
    void reusedRefreshTokenRevokesItsSessionAndTokenFamily() {
        var sessionId = java.util.UUID.randomUUID();
        UserSession session = new UserSession();
        session.setSessionId(sessionId);
        RefreshToken reused = new RefreshToken();
        reused.setSessionId(sessionId);
        reused.setRevokedAt(Instant.now());
        RefreshToken replacement = new RefreshToken();
        replacement.setSessionId(sessionId);
        when(refreshTokens.findByTokenHash(TokenHasher.sha256("reused-token")))
                .thenReturn(Optional.of(reused));
        when(refreshTokens.findBySessionId(sessionId)).thenReturn(List.of(reused, replacement));
        when(sessions.findBySessionId(sessionId)).thenReturn(Optional.of(session));

        assertThrows(InvalidRefreshTokenException.class,
                () -> service.refresh(new RefreshTokenRequest("reused-token"), "trace-reuse"));

        assertEquals("REVOKED", session.getStatus());
        assertNotNull(session.getRevokedAt());
        assertNotNull(replacement.getRevokedAt());
        verify(sessions).save(session);
        verify(refreshTokens, times(2)).save(any());
    }

    @Test
    void disabledEmailDoesNotLookUpAccountOrExposeItsExistence() {
        assertThrows(ServiceUnavailableException.class, () -> service.forgotPassword(
                new ForgotPasswordRequest("alice@example.test", "alice"), "trace-reset"));
        verifyNoInteractions(users);
        verifyNoInteractions(resetTokens);
    }

    @Test
    void passwordResetEmailUsesAuthoritativeAccountAddressAndReturnsNoToken() {
        when(emailService.isEnabled()).thenReturn(true);
        when(users.findByUsername("alice")).thenReturn(Optional.of(user()));
        when(resetTokens.findByUserIdAndConsumedAtIsNull(1L)).thenReturn(List.of());

        var response = service.forgotPassword(
                new ForgotPasswordRequest("alice@example.test", "alice"), "trace-reset");

        assertNull(response.resetRequestId());
        assertNull(response.expiryTime());
        org.mockito.ArgumentCaptor<String> message = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(emailService).sendEmail(eq("alice@example.test"), eq("BaselTrack password reset"),
                message.capture());
        Matcher tokenMatcher = Pattern.compile("token=([A-Za-z0-9_-]+)").matcher(message.getValue());
        assertTrue(tokenMatcher.find());
        String rawToken = tokenMatcher.group(1);
        org.mockito.ArgumentCaptor<PasswordResetToken> savedToken =
                org.mockito.ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(resetTokens).save(savedToken.capture());
        assertNotEquals(rawToken, savedToken.getValue().getTokenHash());
        assertEquals(TokenHasher.sha256(rawToken), savedToken.getValue().getTokenHash());
    }

    private static User user() {
        User user = new User();
        user.setId(1L);
        user.setUsername("alice");
        user.setEmail("alice@example.test");
        user.setPasswordHash("encoded");
        user.setStatus("ACTIVE");
        user.setPasswordExpiresAt(Instant.now().plusSeconds(3600));
        return user;
    }

    private static PasswordPolicy policy() {
        PasswordPolicy policy = new PasswordPolicy();
        policy.setLockoutAttempts(5);
        return policy;
    }
}
