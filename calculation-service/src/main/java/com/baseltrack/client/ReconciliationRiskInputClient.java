package com.baseltrack.client;

import com.baseltrack.response.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "reconciliation-service")
public interface ReconciliationRiskInputClient {
    String BANK_SCOPE_HEADER = "X-Calculation-Bank-Scope";

    @GetMapping("/api/dq/validated-risk-inputs")
    ApiResponse<ValidatedRiskInputsResponse> getValidatedRiskInputs(
            @RequestHeader(BANK_SCOPE_HEADER) Long bankId);

    record ValidatedRiskInputsResponse(Boolean eligible, String status, String reason) {}
}
