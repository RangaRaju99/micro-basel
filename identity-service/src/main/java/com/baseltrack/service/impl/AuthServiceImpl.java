package com.baseltrack.service.impl;

import com.baseltrack.dto.request.*;
import com.baseltrack.dto.response.*;
import com.baseltrack.entity.*;
import com.baseltrack.exception.*;
import com.baseltrack.mapper.IdentityMapper;
import com.baseltrack.repository.*;
import com.baseltrack.security.*;
import com.baseltrack.service.*;
import com.baseltrack.util.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

/**
 * Implements authentication business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
@Slf4j
public class AuthServiceImpl implements AuthService {
        private final UserRepository users;
        private final PasswordPolicyRepository policies;
        private final PasswordHistoryRepository history;
        private final UserSessionRepository sessions;
        private final RefreshTokenRepository refreshTokens;
        private final PasswordResetTokenRepository resetTokens;
        private final AuthorizationContextService authorization;
        private final JwtTokenService jwt;
        private final PasswordEncoder encoder;
        private final AuthenticationAttemptService attempts;
        private final AuditService audit;
        private final long refreshExpirationMs;
        private final long sessionLifetimeMs;

        public AuthServiceImpl(UserRepository users, PasswordPolicyRepository policies,
                        PasswordHistoryRepository history, UserSessionRepository sessions,
                        RefreshTokenRepository refreshTokens, PasswordResetTokenRepository resetTokens,
                        AuthorizationContextService authorization, JwtTokenService jwt, PasswordEncoder encoder,
                        AuthenticationAttemptService attempts, AuditService audit,
                        @Value("${jwt.refresh-token-expiration-ms:604800000}") long refreshExpirationMs,
                        @Value("${session.absolute-lifetime-ms:28800000}") long sessionLifetimeMs) {
                this.users = users;
                this.policies = policies;
                this.history = history;
                this.sessions = sessions;
                this.refreshTokens = refreshTokens;
                this.resetTokens = resetTokens;
                this.authorization = authorization;
                this.jwt = jwt;
                this.encoder = encoder;
                this.attempts = attempts;
                this.audit = audit;
                this.refreshExpirationMs = refreshExpirationMs;
                this.sessionLifetimeMs = sessionLifetimeMs;
        }

        /**
         * Authenticates credentials, applies account and password-policy checks,
         * and starts a session with access and refresh tokens.
         *
         * @param request validated username and password
         * @param traceId correlation identifier for the authentication audit event
         * @return access and refresh tokens with the authenticated user context
         * @throws InvalidCredentialsException when the username or password is invalid
         * @throws AccountLockedException when the account is locked
         * @throws AccountDisabledException when the account is inactive
         * @throws InvalidPasswordException when the password has expired
         */
        @Override
        @Transactional(noRollbackFor = InvalidCredentialsException.class)
        public LoginResponse login(LoginRequest request, String traceId) {
                User user = users.findByUsername(request.username())
                                .orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"));
                if (!encoder.matches(request.password(), user.getPasswordHash())) {
                        attempts.failed(user);
                        throw new InvalidCredentialsException("Invalid username or password");
                }
                if (user.isAccountLocked() || "LOCKED".equals(user.getStatus()))
                        throw new AccountLockedException("Account is locked");
                if (!"ACTIVE".equals(user.getStatus()))
                        throw new AccountDisabledException("Account is disabled");
                policies.findById(1L).orElseThrow();
                if (user.getPasswordExpiresAt() != null && user.getPasswordExpiresAt().isBefore(Instant.now()))
                        throw new InvalidPasswordException("Password has expired");
                return issueLogin(user, traceId, "LOGIN_SUCCESS");
        }

        /**
         * Completes OTP authentication for an eligible user and starts a session.
         *
         * @param user user whose OTP has already been verified
         * @param traceId correlation identifier for the authentication audit event
         * @return access and refresh tokens with the authenticated user context
         * @throws InvalidCredentialsException when the user is locked, inactive, or expired
         */
        @Override
        @Transactional
        public LoginResponse loginAfterOtp(User user, String traceId) {
                if (user.isAccountLocked() || !"ACTIVE".equals(user.getStatus())
                                || (user.getPasswordExpiresAt() != null
                                                && user.getPasswordExpiresAt().isBefore(Instant.now()))) {
                        throw new InvalidCredentialsException("Invalid username or password");
                }
                return issueLogin(user, traceId, "LOGIN_OTP_SUCCESS");
        }

        private LoginResponse issueLogin(User user, String traceId, String auditAction) {
                attempts.succeeded(user);
                AuthorizationContext context = authorization.forUser(user.getId());
                Instant now = Instant.now();
                UUID sessionId = UUID.randomUUID();
                UserSession session = new UserSession();
                session.setSessionId(sessionId);
                session.setUserId(user.getId());
                session.setExpiresAt(now.plusMillis(sessionLifetimeMs));
                session.setRefreshTokenHash(null);
                sessions.save(session);
                String refresh = UUID.randomUUID() + UUID.randomUUID().toString();
                String hash = TokenHasher.sha256(refresh);
                RefreshToken token = new RefreshToken();
                token.setTokenHash(hash);
                token.setSessionId(sessionId);
                token.setUserId(user.getId());
                token.setExpiresAt(now.plusMillis(refreshExpirationMs));
                refreshTokens.save(token);
                session.setRefreshTokenHash(hash);
                sessions.save(session);
                String access = jwt.createAccessToken(String.valueOf(user.getId()), user.getUsername(),
                                List.of(context.role()), context.permissions(), context.bankIds(),
                                sessionId.toString());
                audit.record(user.getId(), auditAction, "USER", String.valueOf(user.getId()), traceId);
                log.info("AUTHENTICATION_SUCCEEDED action={} userId={} sessionId={}",
                                auditAction, user.getId(), sessionId);
                return new LoginResponse(access, refresh, user.getId(), user.getUsername(), context.role(),
                                context.bankIds(), now);
        }

        /**
         * Logs out the authenticated user's session, revokes its refresh tokens,
         * and records the audit event.
         *
         * @param sessionId session to terminate
         * @param traceId correlation identifier for the audit event
         * @return confirmation and logout time
         * @throws ResourceNotFoundException when the session does not exist
         * @throws BankAccessDeniedException when the session belongs to another user
         */
        @Override
        @Transactional
        public MessageResponse logout(UUID sessionId, String traceId) {
                UserSession session = sessions.findBySessionId(sessionId)
                                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));
                GatewayPrincipal principal = principal();
                if (!session.getUserId().toString().equals(principal.userId()))
                        throw new BankAccessDeniedException("Session does not belong to the authenticated user");
                Instant now = Instant.now();
                session.setStatus("LOGGED_OUT");
                session.setLogoutAt(now);
                sessions.save(session);
                refreshTokens.findBySessionId(sessionId).forEach(t -> {
                        t.setRevokedAt(now);
                        refreshTokens.save(t);
                });
                audit.record(Long.valueOf(principal.userId()), "LOGOUT", "SESSION", sessionId.toString(), traceId);
                log.info("SESSION_LOGGED_OUT userId={} sessionId={}", principal.userId(), sessionId);
                return new MessageResponse("Logout completed", now);
        }

        /**
         * Rotates a refresh token and issues a new access token for the active session.
         *
         * @param request refresh token to rotate
         * @param traceId correlation identifier for the audit event
         * @return replacement access and refresh tokens
         * @throws InvalidRefreshTokenException when the token is invalid, expired, or revoked
         * @throws SessionExpiredException when the associated session is no longer active
         * @throws AccountDisabledException when the user is no longer active
         */
        @Override
        @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
        public TokenResponse refresh(RefreshTokenRequest request, String traceId) {
                String hash = TokenHasher.sha256(request.refreshToken());
                RefreshToken old = refreshTokens.findByTokenHash(hash)
                                .orElseThrow(() -> new InvalidRefreshTokenException("Refresh token is invalid"));
                if (old.getRevokedAt() != null || old.getExpiresAt().isBefore(Instant.now())) {
                        revokeFamily(old.getSessionId());
                        throw new InvalidRefreshTokenException("Refresh token is expired or revoked");
                }
                UserSession session = sessions.findBySessionId(old.getSessionId())
                                .orElseThrow(() -> new SessionExpiredException("Session not found"));
                if (!"ACTIVE".equals(session.getStatus()) || session.getExpiresAt().isBefore(Instant.now()))
                        throw new SessionExpiredException("Session is expired");
                User user = users.findById(old.getUserId()).orElseThrow();
                if (!"ACTIVE".equals(user.getStatus()) || user.isAccountLocked())
                        throw new AccountDisabledException("Account is not active");
                AuthorizationContext context = authorization.forUser(user.getId());
                Instant now = Instant.now();
                String replacement = UUID.randomUUID() + UUID.randomUUID().toString();
                String replacementHash = TokenHasher.sha256(replacement);
                old.setRevokedAt(now);
                old.setReplacedByHash(replacementHash);
                refreshTokens.save(old);
                RefreshToken next = new RefreshToken();
                next.setTokenHash(replacementHash);
                next.setSessionId(session.getSessionId());
                next.setUserId(user.getId());
                next.setExpiresAt(now.plusMillis(refreshExpirationMs));
                refreshTokens.save(next);
                session.setRefreshTokenHash(replacementHash);
                sessions.save(session);
                String access = jwt.createAccessToken(String.valueOf(user.getId()), user.getUsername(),
                                List.of(context.role()), context.permissions(), context.bankIds(),
                                session.getSessionId().toString());
                audit.record(user.getId(), "TOKEN_REFRESHED", "SESSION", session.getSessionId().toString(), traceId);
                log.info("SESSION_REFRESHED userId={} sessionId={}", user.getId(), session.getSessionId());
                return new TokenResponse(access, replacement);
        }

        @Override
        public MessageResponse forgotPassword(ForgotPasswordRequest request, String traceId) {
                return new MessageResponse(
                                "Continue with an unused administrator-issued PASSWORD_RESET OTP. If you have none, contact your administrator through the approved identity-verification process.",
                                Instant.now());
        }

        @Override
        @Transactional(readOnly = true)
        public ResetTokenResponse validateResetToken(ResetTokenRequest request, String traceId) {
                PasswordResetToken token = resetToken(request.token());
                return new ResetTokenResponse(true, token.getExpiresAt());
        }

        /**
         * Validates reset authorization and password policy, changes the password,
         * consumes outstanding reset tokens, and revokes existing sessions.
         *
         * @param request validated reset token and new password
         * @param traceId correlation identifier for the audit event
         * @return password-reset confirmation and completion time
         * @throws InvalidPasswordException when confirmation does not match
         * @throws InvalidResetTokenException when the reset token is invalid or expired
         * @throws PasswordPolicyViolationException when password policy or history is violated
         */
        @Override
        @Transactional
        public MessageResponse resetPassword(ResetPasswordRequest request, String traceId) {
                if (!request.newPassword().equals(request.confirmPassword()))
                        throw new InvalidPasswordException("Password confirmation does not match");
                String tokenHash = TokenHasher.sha256(request.token());
                PasswordResetToken observed = resetTokens.findFirstByTokenHash(tokenHash)
                                .orElseThrow(() -> new InvalidResetTokenException("Reset token is invalid"));
                User user = users.findLockedById(observed.getUserId())
                                .orElseThrow(() -> new InvalidResetTokenException("Reset token is invalid"));
                PasswordResetToken reset = resetTokens.findByTokenHash(tokenHash)
                                .orElseThrow(() -> new InvalidResetTokenException("Reset token is invalid"));
                validateResetAuthorization(reset);
                if (!"ACTIVE".equals(user.getStatus()) && !"LOCKED".equals(user.getStatus()))
                        throw new AccountDisabledException("Account is not active");
                PasswordPolicy policy = policies.findById(1L).orElseThrow();
                PasswordValidator.validate(request.newPassword(), policy);
                validateHistory(user, request.newPassword(), policy);
                Instant now = Instant.now();
                String encodedPassword = encoder.encode(request.newPassword());
                user.setPasswordHash(encodedPassword);
                user.setPasswordChangedAt(now);
                user.setPasswordExpiresAt(now.plus(Duration.ofDays(policy.getExpiryDays())));
                users.save(user);
                history.save(passwordHistory(user, encodedPassword));
                for (PasswordResetToken outstanding : resetTokens.findByUserIdAndConsumedAtIsNull(user.getId())) {
                        outstanding.setConsumedAt(now);
                        resetTokens.save(outstanding);
                }
                revokeSessions(user.getId());
                audit.record(user.getId(), "PASSWORD_RESET", "USER", String.valueOf(user.getId()), traceId);
                log.info("PASSWORD_RESET_COMPLETED userId={}", user.getId());
                return new MessageResponse("Password reset completed", now);
        }

        /**
         * Changes the authenticated user's password and revokes active sessions.
         *
         * @param request current and replacement passwords
         * @param traceId correlation identifier for the audit event
         * @return password-change confirmation and completion time
         * @throws InvalidPasswordException when the current password or confirmation is invalid
         * @throws PasswordPolicyViolationException when password policy or history is violated
         */
        @Override
        @Transactional
        public MessageResponse changePassword(ChangePasswordRequest request, String traceId) {
                GatewayPrincipal principal = principal();
                User user = users.findById(Long.valueOf(principal.userId())).orElseThrow();
                if (!encoder.matches(request.oldPassword(), user.getPasswordHash()))
                        throw new InvalidPasswordException("Old password is invalid");
                if (!request.newPassword().equals(request.confirmPassword()))
                        throw new InvalidPasswordException("Password confirmation does not match");
                PasswordPolicy policy = policies.findById(1L).orElseThrow();
                PasswordValidator.validate(request.newPassword(), policy);
                validateHistory(user, request.newPassword(), policy);
                String encoded = encoder.encode(request.newPassword());
                user.setPasswordHash(encoded);
                user.setPasswordChangedAt(Instant.now());
                user.setPasswordExpiresAt(Instant.now().plus(Duration.ofDays(policy.getExpiryDays())));
                users.save(user);
                history.save(passwordHistory(user, encoded));
                revokeSessions(user.getId());
                audit.record(user.getId(), "PASSWORD_CHANGED", "USER", String.valueOf(user.getId()), traceId);
                log.info("PASSWORD_CHANGED userId={}", user.getId());
                return new MessageResponse("Password changed successfully", Instant.now());
        }

        private PasswordResetToken resetToken(String raw) {
                PasswordResetToken token = resetTokens.findFirstByTokenHash(TokenHasher.sha256(raw))
                                .orElseThrow(() -> new InvalidResetTokenException("Reset token is invalid"));
                validateResetAuthorization(token);
                return token;
        }

        private static void validateResetAuthorization(PasswordResetToken token) {
                if (token.getConsumedAt() != null)
                        throw new InvalidResetTokenException("Reset token has already been used");
                if (token.getExpiresAt().isBefore(Instant.now()))
                        throw new InvalidResetTokenException("Reset token has expired");
        }

        private void validateHistory(User user, String password, PasswordPolicy policy) {
                history.findByUserIdOrderByChangedAtDesc(user.getId()).stream().limit(policy.getHistoryCount())
                                .forEach(h -> {
                                        if (encoder.matches(password, h.getPasswordHash()))
                                                throw new PasswordPolicyViolationException(
                                                                "Password was used recently");
                                });
        }

        private PasswordHistory passwordHistory(User user, String encoded) {
                PasswordHistory h = new PasswordHistory();
                h.setUserId(user.getId());
                h.setPasswordHash(encoded);
                return h;
        }

        private void revokeSessions(Long userId) {
                Instant now = Instant.now();
                sessions.findByUserId(userId).forEach(s -> {
                        if ("ACTIVE".equals(s.getStatus())) {
                                s.setStatus("REVOKED");
                                s.setRevokedAt(now);
                                sessions.save(s);
                        }
                        refreshTokens.findBySessionId(s.getSessionId()).forEach(t -> {
                                t.setRevokedAt(now);
                                refreshTokens.save(t);
                        });
                });
        }

        private void revokeFamily(UUID sessionId) {
                Instant now = Instant.now();
                sessions.findBySessionId(sessionId).ifPresent(session -> {
                        if ("ACTIVE".equals(session.getStatus())) {
                                session.setStatus("REVOKED");
                                session.setRevokedAt(now);
                                sessions.save(session);
                        }
                });
                refreshTokens.findBySessionId(sessionId).forEach(t -> {
                        t.setRevokedAt(now);
                        refreshTokens.save(t);
                });
        }

        private GatewayPrincipal principal() {
                var auth = org.springframework.security.core.context.SecurityContextHolder.getContext()
                                .getAuthentication();
                if (auth == null || !(auth.getPrincipal() instanceof GatewayPrincipal p))
                        throw new InvalidCredentialsException("Authenticated principal is unavailable");
                return p;
        }
}
