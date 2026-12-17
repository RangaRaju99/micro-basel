package com.baseltrack.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;

import com.baseltrack.dto.request.AccessCodeLoginRequest;
import com.baseltrack.dto.request.GenerateAccessCodeBatchRequest;
import com.baseltrack.dto.request.VerifyPasswordResetOtpRequest;
import com.baseltrack.dto.response.LoginResponse;
import com.baseltrack.entity.AccessCodePurpose;
import com.baseltrack.entity.PasswordPolicy;
import com.baseltrack.entity.PasswordResetToken;
import com.baseltrack.entity.User;
import com.baseltrack.entity.UserAccessCode;
import com.baseltrack.exception.InvalidCredentialsException;
import com.baseltrack.exception.InvalidRequestException;
import com.baseltrack.mapper.IdentityMapper;
import com.baseltrack.repository.PasswordPolicyRepository;
import com.baseltrack.repository.PasswordResetTokenRepository;
import com.baseltrack.repository.OtpAttemptRateLimitRepository;
import com.baseltrack.repository.UserAccessCodeRepository;
import com.baseltrack.repository.UserRepository;
import com.baseltrack.security.GatewayPrincipal;
import com.baseltrack.service.AuditService;
import com.baseltrack.service.AuthService;
import com.baseltrack.util.TokenHasher;
import jakarta.validation.Validation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Covers one-time generation, OTP purposes, failure handling, and lock annotations. */
@ExtendWith(MockitoExtension.class)
class AccessCodeServiceImplTest {
    @Mock UserRepository users;
    @Mock UserAccessCodeRepository accessCodes;
    @Mock PasswordResetTokenRepository resetTokens;
    @Mock PasswordPolicyRepository policies;
    @Mock OtpAttemptRateLimitRepository rateLimits;
    @Mock PasswordEncoder encoder;
    @Mock AuthenticationAttemptService attempts;
    @Mock AuthService authService;
    @Mock AuditService audit;
    @Mock IdentityMapper mapper;

    private AccessCodeServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AccessCodeServiceImpl(users, accessCodes, resetTokens, policies,
                new OtpAttemptRateLimiter(rateLimits), encoder, attempts, authService, audit, mapper, 86_400_000L,
                900_000L, 900_000L);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void generatesOneHundredUniquePlaintextCodesButPersistsOnlyBcryptHashes() {
        User user = user();
        authenticateAdmin();
        when(users.findByUsername("alice")).thenReturn(Optional.of(user));
        when(accessCodes.findUnconsumedForUpdate(1L, AccessCodePurpose.LOGIN)).thenReturn(List.of());
        when(encoder.encode(any(String.class)))
                .thenAnswer(invocation -> "bcrypt:" + invocation.getArgument(0));
        when(accessCodes.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.generateBatch(
                new GenerateAccessCodeBatchRequest("alice", AccessCodePurpose.LOGIN, 100, false),
                "trace-generate");

        assertEquals(100, result.codes().size());
        assertEquals(100, result.codes().stream().collect(Collectors.toSet()).size());
        assertEquals(12, result.codes().get(0).length());
        ArgumentCaptor<List<UserAccessCode>> saved = ArgumentCaptor.forClass(List.class);
        verify(accessCodes).saveAll(saved.capture());
        assertEquals(100, saved.getValue().size());
        for (int index = 0; index < result.codes().size(); index++) {
            assertNotEquals(result.codes().get(index), saved.getValue().get(index).getCodeHash());
            assertEquals("bcrypt:" + result.codes().get(index),
                    saved.getValue().get(index).getCodeHash());
            assertEquals(AccessCodePurpose.LOGIN, saved.getValue().get(index).getPurpose());
        }
    }

    @Test
    void requestValidationAllowsOneHundredCodesAndRejectsOneHundredOne() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            var maximumBatch = new GenerateAccessCodeBatchRequest(
                    "alice", AccessCodePurpose.LOGIN, 100, false);
            var oversizedBatch = new GenerateAccessCodeBatchRequest(
                    "alice", AccessCodePurpose.LOGIN, 101, false);

            assertTrue(validator.validate(maximumBatch).isEmpty());
            assertTrue(validator.validate(oversizedBatch).stream()
                    .anyMatch(violation -> violation.getPropertyPath().toString().equals("count")));
        }
    }

    @Test
    void rejectsBatchThatWouldExceedOneHundredActiveCodes() {
        User user = user();
        authenticateAdmin();
        when(users.findByUsername("alice")).thenReturn(Optional.of(user));
        when(accessCodes.findUnconsumedForUpdate(1L, AccessCodePurpose.LOGIN))
                .thenReturn(IntStream.range(0, 100)
                        .mapToObj(index -> code(AccessCodePurpose.LOGIN, "bcrypt:existing-" + index))
                        .toList());

        assertThrows(InvalidRequestException.class, () -> service.generateBatch(
                new GenerateAccessCodeBatchRequest("alice", AccessCodePurpose.LOGIN, 1, false),
                "trace-over-limit"));

        verify(encoder, never()).encode(any(String.class));
        verify(accessCodes, never()).saveAll(anyList());
    }

    @Test
    void statusUsesUnlockedUserLookupForReadOnlyTransaction() {
        when(users.findByUsernameWithoutLock("alice")).thenReturn(Optional.of(user()));
        when(accessCodes.findAllByUserIdAndPurposeOrderByCreatedAtDesc(
                1L, AccessCodePurpose.PASSWORD_RESET)).thenReturn(List.of());

        var result = service.status("alice", AccessCodePurpose.PASSWORD_RESET);

        assertEquals("alice", result.employeeId());
        assertEquals(AccessCodePurpose.PASSWORD_RESET, result.purpose());
        assertEquals(0, result.unused());
        assertEquals(0, result.used());
        assertEquals(0, result.expired());
        assertEquals(0, result.revoked());
        verify(users).findByUsernameWithoutLock("alice");
        verify(users, never()).findByUsername("alice");
    }

    @Test
    void consumesValidLoginOtpOnceAndDelegatesExistingJwtSessionIssuance() {
        User user = user();
        UserAccessCode code = code(AccessCodePurpose.LOGIN, "bcrypt:123456789012");
        when(users.findByUsername("alice")).thenReturn(Optional.of(user));
        when(rateLimits.recordAttempt(any(), eq("LOGIN"))).thenReturn(1);
        when(rateLimits.findRequestCount(any(), eq("LOGIN"))).thenReturn(1);
        when(accessCodes.findUsableForUpdate(eq(1L), eq(AccessCodePurpose.LOGIN), any()))
                .thenReturn(List.of(code));
        when(encoder.matches("123456789012", code.getCodeHash())).thenReturn(true);
        when(accessCodes.save(code)).thenReturn(code);
        LoginResponse expected = new LoginResponse("access", "refresh", 1L, "alice",
                "ADMIN", List.of("1"), Instant.now());
        when(authService.loginAfterOtp(user, "trace-login")).thenReturn(expected);

        LoginResponse response = service.login(
                new AccessCodeLoginRequest("alice", "123456789012"), "trace-login");

        assertEquals(expected, response);
        assertNotNull(code.getUsedAt());
        verify(accessCodes).save(code);
        verify(authService).loginAfterOtp(user, "trace-login");
    }

    @Test
    void wrongOtpUsesGenericErrorAndPersistsAccountAndCodeFailureCounts() {
        User user = user();
        UserAccessCode code = code(AccessCodePurpose.LOGIN, "bcrypt:expected");
        PasswordPolicy policy = new PasswordPolicy();
        policy.setLockoutAttempts(3);
        when(users.findByUsername("alice")).thenReturn(Optional.of(user));
        when(rateLimits.recordAttempt(any(), eq("LOGIN"))).thenReturn(1);
        when(rateLimits.findRequestCount(any(), eq("LOGIN"))).thenReturn(1);
        when(accessCodes.findUsableForUpdate(eq(1L), eq(AccessCodePurpose.LOGIN), any()))
                .thenReturn(List.of(code));
        when(encoder.matches("wrong", code.getCodeHash())).thenReturn(false);
        when(policies.findById(1L)).thenReturn(Optional.of(policy));

        assertThrows(InvalidCredentialsException.class,
                () -> service.login(new AccessCodeLoginRequest("alice", "wrong"), "trace-fail"));

        assertEquals(1, code.getFailedAttempts());
        verify(accessCodes).saveAll(List.of(code));
        verify(attempts).failed(user);
    }

    @Test
    void expiredUsedRevokedAndWrongPurposeCodesCannotBeConsumed() {
        User user = user();
        UserAccessCode expired = code(AccessCodePurpose.LOGIN, "bcrypt:expired");
        expired.setExpiresAt(Instant.now().minusSeconds(1));
        UserAccessCode used = code(AccessCodePurpose.LOGIN, "bcrypt:used");
        used.setUsedAt(Instant.now());
        UserAccessCode revoked = code(AccessCodePurpose.LOGIN, "bcrypt:revoked");
        revoked.setRevoked(true);
        UserAccessCode wrongPurpose = code(AccessCodePurpose.PASSWORD_RESET, "bcrypt:otp");
        when(users.findByUsername("alice")).thenReturn(Optional.of(user));
        when(rateLimits.recordAttempt(any(), eq("LOGIN"))).thenReturn(1);
        when(rateLimits.findRequestCount(any(), eq("LOGIN"))).thenReturn(1);
        when(accessCodes.findUsableForUpdate(eq(1L), eq(AccessCodePurpose.LOGIN), any()))
                .thenReturn(List.of(expired, used, revoked, wrongPurpose));

        assertThrows(InvalidCredentialsException.class,
                () -> service.login(new AccessCodeLoginRequest("alice", "otp"), "trace-invalid"));

        verify(encoder, never()).matches(any(String.class), any(String.class));
        verify(accessCodes, never()).saveAll(anyList());
        verify(attempts).failed(user);
    }

    @Test
    void resetPurposeOtpCreatesOnlyHashedShortLivedAuthorization() {
        User user = user();
        UserAccessCode code = code(AccessCodePurpose.PASSWORD_RESET, "bcrypt:reset-code");
        when(users.findByUsername("alice")).thenReturn(Optional.of(user));
        when(rateLimits.recordAttempt(any(), eq("PASSWORD_RESET"))).thenReturn(1);
        when(rateLimits.findRequestCount(any(), eq("PASSWORD_RESET"))).thenReturn(1);
        when(accessCodes.findUsableForUpdate(
                eq(1L), eq(AccessCodePurpose.PASSWORD_RESET), any())).thenReturn(List.of(code));
        when(encoder.matches("reset-code", code.getCodeHash())).thenReturn(true);
        when(accessCodes.save(code)).thenReturn(code);
        when(resetTokens.save(any(PasswordResetToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.verifyPasswordResetOtp(
                new VerifyPasswordResetOtpRequest("alice", "reset-code"), "trace-reset");

        ArgumentCaptor<PasswordResetToken> saved = ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(resetTokens).save(saved.capture());
        assertEquals(TokenHasher.sha256(result.authorizationToken()), saved.getValue().getTokenHash());
        assertNotEquals(result.authorizationToken(), saved.getValue().getTokenHash());
        assertTrue(saved.getValue().getExpiresAt().isAfter(Instant.now()));
        assertNotNull(code.getUsedAt());
    }

    @Test
    void unknownEmployeeUsesGenericLoginFailure() {
        when(users.findByUsername("missing")).thenReturn(Optional.empty());
        when(rateLimits.recordAttempt(any(), eq("LOGIN"))).thenReturn(1);
        when(rateLimits.findRequestCount(any(), eq("LOGIN"))).thenReturn(1);

        assertThrows(InvalidCredentialsException.class,
                () -> service.login(new AccessCodeLoginRequest("missing", "123456789012"), "trace"));
    }

    @Test
    void otpReadForConsumptionUsesDatabasePessimisticLocking() throws Exception {
        var method = com.baseltrack.repository.UserAccessCodeRepository.class
                .getMethod("findUsableForUpdate", Long.class, AccessCodePurpose.class, Instant.class);
        assertEquals(LockModeType.PESSIMISTIC_WRITE, method.getAnnotation(Lock.class).value());
    }

    private static User user() {
        User user = new User();
        user.setId(1L);
        user.setUsername("alice");
        user.setStatus("ACTIVE");
        user.setPasswordExpiresAt(Instant.now().plusSeconds(3600));
        return user;
    }

    private static UserAccessCode code(AccessCodePurpose purpose, String hash) {
        UserAccessCode code = new UserAccessCode();
        code.setBatchId(UUID.randomUUID());
        code.setUserId(1L);
        code.setCodeHash(hash);
        code.setPurpose(purpose);
        code.setExpiresAt(Instant.now().plusSeconds(3600));
        return code;
    }

    private static void authenticateAdmin() {
        GatewayPrincipal principal = new GatewayPrincipal(
                "99", "admin", List.of("Super Admin"),
                List.of("USER_ACCESS_CODE_MANAGE"), List.of(), "session");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, List.of()));
    }
}
