package com.baseltrack.service.impl;

import com.baseltrack.entity.AccessCodePurpose;
import com.baseltrack.exception.InvalidCredentialsException;
import com.baseltrack.repository.OtpAttemptRateLimitRepository;
import com.baseltrack.util.TokenHasher;
import java.util.Map;
import java.util.UUID;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Enforces database-backed per-identifier OTP request limits without revealing account existence.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
@Service
@Slf4j
public class OtpAttemptRateLimiter {
    private static final int LOGIN_REQUEST_LIMIT = 10;
    private static final int PASSWORD_RESET_REQUEST_LIMIT = 5;

    private final OtpAttemptRateLimitRepository repository;

    public OtpAttemptRateLimiter(OtpAttemptRateLimitRepository repository) {
        this.repository = repository;
    }

    @Transactional(noRollbackFor = InvalidCredentialsException.class)
    public void assertAllowed(String employeeId, AccessCodePurpose purpose) {
        String normalized = employeeId.trim().toLowerCase(Locale.ROOT);
        String subjectHash = TokenHasher.sha256(normalized);
        repository.recordAttempt(subjectHash, purpose.name());
        Integer attempts = repository.findRequestCount(subjectHash, purpose.name());
        int limit = purpose == AccessCodePurpose.LOGIN
                ? LOGIN_REQUEST_LIMIT : PASSWORD_RESET_REQUEST_LIMIT;
        if (attempts == null || attempts > limit) {
            throw new InvalidCredentialsException("Invalid username or password");
        }
    }

    @Scheduled(fixedDelayString = "${access-code.rate-limit-cleanup-interval-ms:3600000}")
    @Transactional
    public void cleanupExpiredWindows() {
        Map<String, String> previousMdc = MDC.getCopyOfContextMap();
        String jobId = UUID.randomUUID().toString();
        MDC.put("traceId", jobId);
        MDC.put("jobId", jobId);
        MDC.put("employeeId", "SYSTEM");
        long startedAt = System.nanoTime();
        log.debug("SCHEDULED_JOB_STARTED job=otp-rate-limit-cleanup");
        try {
            int deleted = repository.deleteExpiredWindows();
            if (deleted > 0) {
                log.info("SCHEDULED_JOB_COMPLETED job=otp-rate-limit-cleanup deleted={} durationMs={}",
                        deleted, TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt));
            } else {
                log.debug("SCHEDULED_JOB_COMPLETED job=otp-rate-limit-cleanup deleted=0 durationMs={}",
                        TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt));
            }
        } catch (RuntimeException exception) {
            log.error("SCHEDULED_JOB_FAILED job=otp-rate-limit-cleanup", exception);
            throw exception;
        } finally {
            if (previousMdc == null) {
                MDC.clear();
            } else {
                MDC.setContextMap(previousMdc);
            }
        }
    }
}
