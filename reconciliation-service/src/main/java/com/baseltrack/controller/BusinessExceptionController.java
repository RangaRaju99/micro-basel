package com.baseltrack.controller;

import com.baseltrack.dto.request.WorkflowRequests;
import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.security.GatewayPrincipal;
import com.baseltrack.security.PrincipalAccess;
import com.baseltrack.service.BusinessExceptionService;
import com.baseltrack.service.ExceptionMasterService;
import com.baseltrack.service.RootCauseService;
import com.baseltrack.util.PageableRequests;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Owns persisted business exceptions and reads locally owned master values.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
public class BusinessExceptionController {
    private final BusinessExceptionService exceptions;
    private final ExceptionMasterService categories;
    private final RootCauseService rootCauses;

    public BusinessExceptionController(
            BusinessExceptionService exceptions, ExceptionMasterService categories, RootCauseService rootCauses) {
        this.exceptions = exceptions;
        this.categories = categories;
        this.rootCauses = rootCauses;
    }

    @GetMapping("/api/exceptions/master")
    public ResponseEntity<ApiResponse<WorkflowResponses.ExceptionMastersEnvelope>> listCategories(
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok("Exception categories retrieved", trace, categories.listActive()));
    }

    @GetMapping("/api/root-causes/master")
    public ResponseEntity<ApiResponse<WorkflowResponses.RootCausesEnvelope>> listRootCauses(
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok("Root causes retrieved", trace, rootCauses.listActive()));
    }

    @PostMapping("/api/exceptions")
    public ResponseEntity<ApiResponse<WorkflowResponses.BusinessExceptionEnvelope>> create(
            @Valid @RequestBody WorkflowRequests.CreateBusinessExceptionRequest request,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok("Business exception created", trace,
                exceptions.create(request, PrincipalAccess.singleBankId(principal), PrincipalAccess.userId(principal))));
    }

    @GetMapping("/api/exceptions/{exceptionId}")
    public ResponseEntity<ApiResponse<WorkflowResponses.BusinessExceptionEnvelope>> get(
            @PathVariable @Positive Long exceptionId,
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        return ResponseUtil.okTyped(ApiResponse.ok("Business exception retrieved", trace,
                exceptions.get(exceptionId, PrincipalAccess.bankIds(principal))));
    }

    @GetMapping("/api/exceptions")
    public ResponseEntity<ApiResponse<WorkflowResponses.BusinessExceptionsEnvelope>> list(
            @AuthenticationPrincipal GatewayPrincipal principal,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection,
            @RequestHeader(value = "X-Correlation-Id", required = false) String trace) {
        Pageable pageable = PageableRequests.of(page, size, sortBy, sortDirection, "id", "createdAt", "status");
        return ResponseUtil.okTyped(ApiResponse.ok("Business exceptions retrieved", trace,
                exceptions.list(PrincipalAccess.bankIds(principal), status, pageable)));
    }
}
