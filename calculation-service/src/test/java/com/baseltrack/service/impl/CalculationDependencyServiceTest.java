package com.baseltrack.service.impl;

import com.baseltrack.client.ReconciliationRiskInputClient;
import com.baseltrack.exception.BankAccessDeniedException;
import com.baseltrack.exception.CalculationDependencyException;
import com.baseltrack.exception.DownstreamServiceException;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.security.GatewayPrincipal;
import feign.RetryableException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalculationDependencyServiceTest {
    @Mock private ReconciliationRiskInputClient reconciliation;

    @BeforeEach
    void authenticateSingleBank() {
        GatewayPrincipal principal = new GatewayPrincipal(
                "42", "analyst", List.of("CALCULATION_ANALYST"),
                List.of("CALCULATION_READ", "CALCULATION_EXECUTE", "DQ_READ"),
                List.of("7"), "session-1");
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                principal, null, List.of(new SimpleGrantedAuthority("CALCULATION_READ"))));
    }

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void reportsTheProviderEligibilityAndKeepsOverallEligibilityBlockedWithoutOtherProviders() {
        when(reconciliation.getValidatedRiskInputs(7L)).thenReturn(ApiResponse.ok(
                "Retrieved", "trace",
                new ReconciliationRiskInputClient.ValidatedRiskInputsResponse(
                        false, "BLOCKED", "Approved risk evidence is unavailable")));
        CalculationDependencyServiceImpl service = service(reconciliation);

        var response = service.dependencies(LocalDate.parse("2026-03-31"));

        assertFalse(response.eligible());
        assertEquals("BLOCKED", response.dependencies().get(0).status());
        assertEquals("Approved risk evidence is unavailable", response.dependencies().get(0).reason());
        assertEquals("UNAVAILABLE", response.dependencies().get(1).status());
        verify(reconciliation).getValidatedRiskInputs(7L);
    }

    @Test
    void retriesTransientProviderFailuresThenReportsUnavailable() {
        when(reconciliation.getValidatedRiskInputs(7L))
                .thenThrow(new DownstreamServiceException("provider error", 503));
        CalculationDependencyServiceImpl service = service(reconciliation);

        var response = service.dependencies(LocalDate.parse("2026-03-31"));

        assertEquals("UNAVAILABLE", response.dependencies().get(0).status());
        verify(reconciliation, times(3)).getValidatedRiskInputs(7L);
    }

    @Test
    void doesNotRetryAuthorizationFailures() {
        when(reconciliation.getValidatedRiskInputs(7L))
                .thenThrow(new DownstreamServiceException("forbidden", 403));
        CalculationDependencyServiceImpl service = service(reconciliation);

        assertThrows(BankAccessDeniedException.class,
                () -> service.dependencies(LocalDate.parse("2026-03-31")));
        verify(reconciliation).getValidatedRiskInputs(7L);
    }

    @Test
    void rejectsMissingProviderEligibilityInsteadOfDefaultingToBlocked() {
        when(reconciliation.getValidatedRiskInputs(7L)).thenReturn(ApiResponse.ok(
                "Retrieved", "trace",
                new ReconciliationRiskInputClient.ValidatedRiskInputsResponse(
                        null, "BLOCKED", "Approved risk evidence is unavailable")));
        CalculationDependencyServiceImpl service = service(reconciliation);

        assertThrows(CalculationDependencyException.class,
                () -> service.dependencies(LocalDate.parse("2026-03-31")));
    }

    @Test
    void requiresSingleBankScopeForTheReconciliationContract() {
        GatewayPrincipal principal = new GatewayPrincipal(
                "42", "analyst", List.of("CALCULATION_ANALYST"),
                List.of("CALCULATION_READ", "CALCULATION_EXECUTE", "DQ_READ"),
                List.of("7", "8"), "session-1");
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                principal, null, List.of(new SimpleGrantedAuthority("CALCULATION_READ"))));
        CalculationDependencyServiceImpl service = service(reconciliation);

        assertThrows(BankAccessDeniedException.class,
                () -> service.dependencies(LocalDate.parse("2026-03-31")));
        verifyNoInteractions(reconciliation);
    }

    private static CalculationDependencyServiceImpl service(ReconciliationRiskInputClient client) {
        CircuitBreaker circuitBreaker = CircuitBreaker.of(
                "test", CircuitBreakerConfig.custom().minimumNumberOfCalls(1).build());
        Retry retry = Retry.of("test", RetryConfig.custom()
                .maxAttempts(3)
                .waitDuration(Duration.ofMillis(1))
                .retryOnException(exception -> exception instanceof RetryableException
                        || exception instanceof DownstreamServiceException downstream && downstream.retryable())
                .build());
        return new CalculationDependencyServiceImpl(
                new ReconciliationRiskInputProvider(client, circuitBreaker, retry));
    }
}
