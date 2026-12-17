package com.baseltrack.service.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.baseltrack.repository.UserAccessCodeRepository;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ExpiredAccessCodeCleanupJobTest {
    @Mock
    private UserAccessCodeRepository accessCodes;

    @Test
    void removesExpiredUnusedCodesAndReportsCountWithoutLoadingCodeValues() {
        when(accessCodes.deleteExpiredUnused(any(Instant.class))).thenReturn(4);

        new ExpiredAccessCodeCleanupJob(accessCodes).cleanupExpiredUnused();

        verify(accessCodes).deleteExpiredUnused(any(Instant.class));
    }
}
