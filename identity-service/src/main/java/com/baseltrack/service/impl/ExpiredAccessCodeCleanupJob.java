package com.baseltrack.service.impl;

import com.baseltrack.repository.UserAccessCodeRepository;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Removes expired unused OTP rows without deleting used or revoked audit metadata. */
@Component
@Slf4j
public class ExpiredAccessCodeCleanupJob {
    private final UserAccessCodeRepository accessCodes;

    public ExpiredAccessCodeCleanupJob(UserAccessCodeRepository accessCodes) {
        this.accessCodes = accessCodes;
    }

    @Scheduled(fixedDelayString = "${access-code.cleanup-interval-ms:3600000}")
    @Transactional
    public void cleanupExpiredUnused() {
        Map<String, String> previousMdc = MDC.getCopyOfContextMap();
        String jobId = UUID.randomUUID().toString();
        MDC.put("traceId", jobId);
        MDC.put("jobId", jobId);
        MDC.put("employeeId", "SYSTEM");
        long startedAt = System.nanoTime();
        log.info("SCHEDULED_JOB_STARTED job=expired-otp-cleanup");
        try {
            int deleted = accessCodes.deleteExpiredUnused(Instant.now());
            log.info("SCHEDULED_JOB_COMPLETED job=expired-otp-cleanup deleted={} durationMs={}",
                    deleted, TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt));
        } catch (RuntimeException exception) {
            log.error("SCHEDULED_JOB_FAILED job=expired-otp-cleanup", exception);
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
