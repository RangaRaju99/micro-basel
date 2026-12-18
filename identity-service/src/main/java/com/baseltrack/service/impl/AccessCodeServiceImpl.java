package com.baseltrack.service.impl;

import com.baseltrack.dto.request.AccessCodeLoginRequest;
import com.baseltrack.dto.request.GenerateAccessCodeBatchRequest;
import com.baseltrack.dto.request.RevokeAccessCodesRequest;
import com.baseltrack.dto.request.VerifyPasswordResetOtpRequest;
import com.baseltrack.dto.response.AccessCodeMetadataResponse;
import com.baseltrack.dto.response.AccessCodeStatusResponse;
import com.baseltrack.dto.response.GeneratedAccessCodeBatchResponse;
import com.baseltrack.dto.response.LoginResponse;
import com.baseltrack.dto.response.PasswordResetAuthorizationResponse;
import com.baseltrack.entity.AccessCodePurpose;
import com.baseltrack.entity.PasswordPolicy;
import com.baseltrack.entity.PasswordResetToken;
import com.baseltrack.entity.User;
import com.baseltrack.entity.UserAccessCode;
import com.baseltrack.exception.AccountDisabledException;
import com.baseltrack.exception.InvalidCredentialsException;
import com.baseltrack.exception.InvalidRequestException;
import com.baseltrack.exception.InvalidStateException;
import com.baseltrack.exception.ResourceNotFoundException;
import com.baseltrack.mapper.IdentityMapper;
import com.baseltrack.repository.PasswordPolicyRepository;
import com.baseltrack.repository.PasswordResetTokenRepository;
import com.baseltrack.repository.UserAccessCodeRepository;
import com.baseltrack.repository.UserRepository;
import com.baseltrack.security.GatewayPrincipal;
import com.baseltrack.service.AccessCodeService;
import com.baseltrack.service.AuditService;
import com.baseltrack.service.AuthService;
import com.baseltrack.util.TokenHasher;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Implements hashed OTP lifecycle operations and delegates JWT/session issuance.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class AccessCodeServiceImpl implements AccessCodeService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final long OTP_SPACE = 1_000_000_000_000L;
    private static final int MAX_ACTIVE_CODES = 100;

    private final UserRepository users;
    private final UserAccessCodeRepository accessCodes;
    private final PasswordResetTokenRepository resetTokens;
    private final PasswordPolicyRepository policies;
    private final OtpAttemptRateLimiter rateLimiter;
    private final PasswordEncoder encoder;
    private final AuthenticationAttemptService attempts;
    private final AuthService authService;
    private final AuditService audit;
    private final IdentityMapper mapper;
    private final long loginExpirationMs;
    private final long resetOtpExpirationMs;
    private final long resetAuthorizationExpirationMs;

    public AccessCodeServiceImpl(
            UserRepository users,
            UserAccessCodeRepository accessCodes,
            PasswordResetTokenRepository resetTokens,
            PasswordPolicyRepository policies,
            OtpAttemptRateLimiter rateLimiter,
            PasswordEncoder encoder,
            AuthenticationAttemptService attempts,
            AuthService authService,
            AuditService audit,
            IdentityMapper mapper,
            @Value("${access-code.login-expiration-ms:604800000}") long loginExpirationMs,
            @Value("${access-code.password-reset-expiration-ms:900000}") long resetOtpExpirationMs,
            @Value("${password-reset.expiration-ms:900000}") long resetAuthorizationExpirationMs) {
        this.users = users;
        this.accessCodes = accessCodes;
        this.resetTokens = resetTokens;
        this.policies = policies;
        this.rateLimiter = rateLimiter;
        this.encoder = encoder;
        this.attempts = attempts;
        this.authService = authService;
        this.audit = audit;
        this.mapper = mapper;
        this.loginExpirationMs = loginExpirationMs;
        this.resetOtpExpirationMs = resetOtpExpirationMs;
        this.resetAuthorizationExpirationMs = resetAuthorizationExpirationMs;
        if (loginExpirationMs <= 0 || resetOtpExpirationMs <= 0
                || resetAuthorizationExpirationMs <= 0) {
            throw new IllegalArgumentException("OTP and reset authorization expirations must be positive");
        }
    }

    @Override
    @Transactional
    @PreAuthorize("hasAuthority('USER_ACCESS_CODE_MANAGE')")
    public GeneratedAccessCodeBatchResponse generateBatch(
            GenerateAccessCodeBatchRequest request, String traceId) {
        User user = users.findByUsername(request.employeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        if ("DISABLED".equals(user.getStatus())) {
            throw new InvalidStateException("Disabled employees cannot receive OTPs");
        }

        List<UserAccessCode> existing = accessCodes.findUnconsumedForUpdate(
                user.getId(), request.purpose());
        int activeCount = (int) existing.stream()
                .filter(code -> code.getExpiresAt().isAfter(Instant.now())).count();
        if (request.revokePreviousUnused()) {
            existing.forEach(code -> code.setRevoked(true));
            accessCodes.saveAll(existing);
            activeCount = 0;
        }
        if (activeCount + request.count() > MAX_ACTIVE_CODES) {
            throw new InvalidRequestException(
                    "The employee already has the maximum number of unused OTPs; revoke previous OTPs or reduce the batch");
        }

        Instant createdAt = Instant.now();
        long expirationMs = request.purpose() == AccessCodePurpose.LOGIN
                ? loginExpirationMs : resetOtpExpirationMs;
        Instant expiresAt = createdAt.plusMillis(expirationMs);
        UUID batchId = UUID.randomUUID();
        long createdBy = Long.parseLong(currentPrincipal().userId());
        Set<String> unique = new HashSet<>();
        List<String> plaintextCodes = new ArrayList<>(request.count());
        List<UserAccessCode> rows = new ArrayList<>(request.count());
        while (plaintextCodes.size() < request.count()) {
            String code = String.format(Locale.ROOT, "%012d", RANDOM.nextLong(OTP_SPACE));
            if (!unique.add(code)) {
                continue;
            }
            UserAccessCode row = new UserAccessCode();
            row.setBatchId(batchId);
            row.setUserId(user.getId());
            row.setCodeHash(encoder.encode(code));
            row.setPurpose(request.purpose());
            row.setExpiresAt(expiresAt);
            row.setCreatedByUserId(createdBy);
            rows.add(row);
            plaintextCodes.add(code);
        }
        accessCodes.saveAll(rows);
        audit.record(createdBy, "ACCESS_CODE_BATCH_GENERATED", "USER_ACCESS_CODE_BATCH",
                batchId.toString(), traceId);
        return new GeneratedAccessCodeBatchResponse(
                batchId, request.purpose(), request.count(), createdAt, expiresAt,
                List.copyOf(plaintextCodes));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('USER_ACCESS_CODE_MANAGE')")
    public AccessCodeStatusResponse status(String employeeId, AccessCodePurpose purpose) {
        User user = users.findByUsernameWithoutLock(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        Instant now = Instant.now();
        List<UserAccessCode> codes =
                accessCodes.findAllByUserIdAndPurposeOrderByCreatedAtDesc(user.getId(), purpose);
        long unused = codes.stream().filter(code -> !code.isRevoked()
                && code.getUsedAt() == null && code.getExpiresAt().isAfter(now)).count();
        long used = codes.stream().filter(code -> code.getUsedAt() != null).count();
        long expired = codes.stream().filter(code -> !code.isRevoked()
                && code.getUsedAt() == null && !code.getExpiresAt().isAfter(now)).count();
        long revoked = codes.stream().filter(UserAccessCode::isRevoked).count();
        List<AccessCodeMetadataResponse> metadata =
                codes.stream().map(mapper::accessCodeMetadata).toList();
        return new AccessCodeStatusResponse(employeeId, purpose, unused, used, expired, revoked, metadata);
    }

    @Override
    @Transactional
    @PreAuthorize("hasAuthority('USER_ACCESS_CODE_MANAGE')")
    public int revokeUnused(RevokeAccessCodesRequest request, String traceId) {
        User user = users.findByUsername(request.employeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        List<UserAccessCode> codes =
                accessCodes.findUnconsumedForUpdate(user.getId(), request.purpose());
        codes.forEach(code -> code.setRevoked(true));
        accessCodes.saveAll(codes);
        long actorId = Long.parseLong(currentPrincipal().userId());
        audit.record(actorId, "ACCESS_CODES_REVOKED", "USER", user.getId().toString(), traceId);
        return codes.size();
    }

    @Override
    @Transactional(noRollbackFor = InvalidCredentialsException.class)
    public LoginResponse login(AccessCodeLoginRequest request, String traceId) {
        rateLimiter.assertAllowed(request.employeeId(), AccessCodePurpose.LOGIN);
        User user = users.findByUsername(request.employeeId())
                .orElseThrow(AccessCodeServiceImpl::invalidCredentials);
        ensureLoginEligible(user);
        verifyAndConsume(user, AccessCodePurpose.LOGIN, request.otp());
        return authService.loginAfterOtp(user, traceId);
    }

    @Override
    @Transactional(noRollbackFor = InvalidCredentialsException.class)
    public PasswordResetAuthorizationResponse verifyPasswordResetOtp(
            VerifyPasswordResetOtpRequest request, String traceId) {
        rateLimiter.assertAllowed(request.employeeId(), AccessCodePurpose.PASSWORD_RESET);
        User user = users.findByUsername(request.employeeId())
                .orElseThrow(AccessCodeServiceImpl::invalidCredentials);
        ensureResetEligible(user);
        verifyAndConsume(user, AccessCodePurpose.PASSWORD_RESET, request.otp());

        Instant now = Instant.now();
        String rawAuthorization = UUID.randomUUID() + UUID.randomUUID().toString();
        for (PasswordResetToken outstanding : resetTokens.findByUserIdAndConsumedAtIsNull(user.getId())) {
            outstanding.setConsumedAt(now);
            resetTokens.save(outstanding);
        }
        PasswordResetToken authorization = new PasswordResetToken();
        authorization.setTokenHash(TokenHasher.sha256(rawAuthorization));
        authorization.setUserId(user.getId());
        authorization.setExpiresAt(now.plusMillis(resetAuthorizationExpirationMs));
        resetTokens.save(authorization);
        audit.record(user.getId(), "PASSWORD_RESET_OTP_VERIFIED", "USER",
                user.getId().toString(), traceId);
        return new PasswordResetAuthorizationResponse(
                rawAuthorization, authorization.getExpiresAt());
    }

    private UserAccessCode verifyAndConsume(User user, AccessCodePurpose purpose, String otp) {
        Instant now = Instant.now();
        List<UserAccessCode> candidates = accessCodes
                .findUsableForUpdate(user.getId(), purpose, now).stream()
                .filter(code -> code.getPurpose() == purpose)
                .filter(code -> code.getUsedAt() == null && !code.isRevoked())
                .filter(code -> code.getExpiresAt().isAfter(now))
                .toList();
        for (UserAccessCode candidate : candidates) {
            if (candidate.getExpiresAt().isAfter(Instant.now())
                    && encoder.matches(otp, candidate.getCodeHash())) {
                candidate.setUsedAt(now);
                accessCodes.save(candidate);
                return candidate;
            }
        }

        if (!candidates.isEmpty()) {
            int maxAttempts = policies.findById(1L).orElseThrow().getLockoutAttempts();
            for (UserAccessCode candidate : candidates) {
                int failedAttempts = candidate.getFailedAttempts() + 1;
                candidate.setFailedAttempts(failedAttempts);
                if (failedAttempts >= maxAttempts) {
                    candidate.setRevoked(true);
                }
            }
            accessCodes.saveAll(candidates);
        }
        attempts.failed(user);
        throw invalidCredentials();
    }

    private static void ensureLoginEligible(User user) {
        if (user.isAccountLocked()
                || !"ACTIVE".equals(user.getStatus())
                || (user.getPasswordExpiresAt() != null
                        && user.getPasswordExpiresAt().isBefore(Instant.now()))) {
            throw invalidCredentials();
        }
    }

    private static void ensureResetEligible(User user) {
        if (!"ACTIVE".equals(user.getStatus()) && !"LOCKED".equals(user.getStatus())) {
            throw invalidCredentials();
        }
    }

    private static InvalidCredentialsException invalidCredentials() {
        return new InvalidCredentialsException("Invalid username or password");
    }

    private static GatewayPrincipal currentPrincipal() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof GatewayPrincipal principal)) {
            throw new AccountDisabledException("Authenticated administrator is unavailable");
        }
        return principal;
    }
}
