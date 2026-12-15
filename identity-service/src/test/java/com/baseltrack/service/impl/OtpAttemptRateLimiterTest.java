package com.baseltrack.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.baseltrack.entity.AccessCodePurpose;
import com.baseltrack.exception.InvalidCredentialsException;
import com.baseltrack.repository.OtpAttemptRateLimitRepository;
import com.baseltrack.util.TokenHasher;
import org.junit.jupiter.api.AfterEach;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.MDC;

/** Verifies hashed identifiers and generic rate-limit rejection. */
@ExtendWith(MockitoExtension.class)
class OtpAttemptRateLimiterTest {
    @Mock
    private OtpAttemptRateLimitRepository repository;

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void rateLimitTracksHashedNormalizedIdentifiersWithoutStoringEmployeeId() {
        OtpAttemptRateLimiter limiter = new OtpAttemptRateLimiter(repository);
        String normalizedHash = TokenHasher.sha256("emp1001".toLowerCase(Locale.ROOT));
        when(repository.recordAttempt(normalizedHash, "LOGIN")).thenReturn(1);
        when(repository.findRequestCount(normalizedHash, "LOGIN")).thenReturn(1);

        limiter.assertAllowed("EMP1001", AccessCodePurpose.LOGIN);

        verify(repository).recordAttempt(normalizedHash, "LOGIN");
    }

    @Test
    void rateLimitRejectsExcessRequestsWithGenericAuthenticationFailure() {
        OtpAttemptRateLimiter limiter = new OtpAttemptRateLimiter(repository);
        when(repository.recordAttempt(anyString(), eq("PASSWORD_RESET"))).thenReturn(1);
        when(repository.findRequestCount(anyString(), eq("PASSWORD_RESET"))).thenReturn(6);

        assertThrows(InvalidCredentialsException.class,
                () -> limiter.assertAllowed("EMP1001", AccessCodePurpose.PASSWORD_RESET));
    }

    @Test
    void cleanupJobSetsSystemContextAndRestoresMdc() {
        OtpAttemptRateLimiter limiter = new OtpAttemptRateLimiter(repository);
        MDC.put("traceId", "parent-trace");
        MDC.put("employeeId", "parent-user");
        when(repository.deleteExpiredWindows()).thenAnswer(invocation -> {
            assertNotNull(MDC.get("jobId"));
            assertEquals(MDC.get("jobId"), MDC.get("traceId"));
            assertEquals("SYSTEM", MDC.get("employeeId"));
            return 2;
        });

        limiter.cleanupExpiredWindows();

        assertEquals("parent-trace", MDC.get("traceId"));
        assertEquals("parent-user", MDC.get("employeeId"));
        verify(repository).deleteExpiredWindows();
    }
}
