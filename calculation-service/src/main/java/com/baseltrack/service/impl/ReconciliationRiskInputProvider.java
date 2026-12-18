package com.baseltrack.service.impl;

import com.baseltrack.client.ReconciliationRiskInputClient;
import com.baseltrack.dto.response.CalculationResponses.DependencyStatusResponse;
import com.baseltrack.exception.BankAccessDeniedException;
import com.baseltrack.exception.CalculationDependencyException;
import com.baseltrack.exception.DownstreamServiceException;
import com.baseltrack.response.ApiResponse;
import feign.RetryableException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

/**
 * Defines or coordinates reconciliation risk input provider business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
@Component
@Slf4j
public class ReconciliationRiskInputProvider {
    private static final String DEPENDENCY_NAME = "Reconciliation validated risk inputs";
    private final ReconciliationRiskInputClient reconciliation;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public ReconciliationRiskInputProvider(
            ReconciliationRiskInputClient reconciliation,
            CircuitBreaker reconciliationRiskInputsCircuitBreaker,
            Retry reconciliationRiskInputsRetry) {
        this.reconciliation = reconciliation;
        this.circuitBreaker = reconciliationRiskInputsCircuitBreaker;
        this.retry = reconciliationRiskInputsRetry;
    }

    public DependencyStatusResponse forBank(Long bankId) {
        try {
            ApiResponse<ReconciliationRiskInputClient.ValidatedRiskInputsResponse> envelope =
                    circuitBreaker.executeSupplier(
                            () -> retry.executeSupplier(() -> reconciliation.getValidatedRiskInputs(bankId)));
            if (envelope == null || !envelope.isSuccess() || envelope.getData() == null
                    || envelope.getData().eligible() == null
                    || envelope.getData().status() == null || envelope.getData().status().isBlank()) {
                throw new CalculationDependencyException(
                        "Reconciliation returned an invalid validated-risk-inputs response");
            }
            ReconciliationRiskInputClient.ValidatedRiskInputsResponse data = envelope.getData();
            boolean eligibleStatus = "ELIGIBLE".equalsIgnoreCase(data.status());
            if (!eligibleStatus && !"BLOCKED".equalsIgnoreCase(data.status())
                    && !"UNAVAILABLE".equalsIgnoreCase(data.status())) {
                throw new CalculationDependencyException(
                        "Reconciliation returned an unknown validated-risk-input status");
            }
            if (data.eligible() != eligibleStatus) {
                throw new CalculationDependencyException(
                        "Reconciliation returned inconsistent validated-risk-input eligibility");
            }
            return new DependencyStatusResponse(DEPENDENCY_NAME, data.status(), data.reason());
        } catch (DownstreamServiceException exception) {
            if (exception.httpStatus() == 403) {
                throw new BankAccessDeniedException(
                        "The authenticated user lacks permission to read validated risk inputs");
            }
            logUnavailable(exception.getClass().getSimpleName());
            return unavailable();
        } catch (RetryableException | CallNotPermittedException exception) {
            logUnavailable(exception.getClass().getSimpleName());
            return unavailable();
        }
    }

    private static void logUnavailable(String reason) {
        log.warn("DEPENDENCY_RESULT caller=calculation-service target=reconciliation-service operation=validated-risk-inputs outcome=UNAVAILABLE reason={} traceId={}",
                reason, MDC.get("traceId"));
    }

    public static DependencyStatusResponse unavailable() {
        return new DependencyStatusResponse(
                DEPENDENCY_NAME,
                "UNAVAILABLE",
                "Reconciliation validated-risk-inputs service is temporarily unavailable");
    }
}
