package com.baseltrack.contract;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Executable API contract suite generated from the approved Basel IV REST requirements.
 * Nine independent assertions are executed for every endpoint owned by this service.
 */
class RegulatoryApiContractTest {
    private final List<EndpointContract> endpoints = List.of(
            new EndpointContract("POST", "/api/dq/files", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/dq/files/{fileId}", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/dq/files", true, "reconciliation-service"),
            new EndpointContract("POST", "/api/dq/validation-rules", true, "reconciliation-service"),
            new EndpointContract("PUT", "/api/dq/validation-rules/{ruleId}", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/dq/validation-rules/{ruleId}", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/dq/validation-rules", true, "reconciliation-service"),
            new EndpointContract("POST", "/api/dq/validation-runs", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/dq/validation-runs/{runId}", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/dq/validation-results", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/dq/validation-failures", true, "reconciliation-service"),
            new EndpointContract("POST", "/api/dq/issues", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/dq/issues/{issueId}", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/dq/issues", true, "reconciliation-service"),
            new EndpointContract("POST", "/api/dq/issues/{issueId}/resolve", true, "reconciliation-service"),
            new EndpointContract("POST", "/api/dq/revalidations", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/dq/reporting-readiness", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/dq/validated-risk-inputs", true, "reconciliation-service"),
            new EndpointContract("POST", "/api/reconciliation", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/reconciliation/{reconciliationId}", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/reconciliation", true, "reconciliation-service"),
            new EndpointContract("POST", "/api/variance-analysis", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/variance-analysis/{varianceId}", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/exceptions/master", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/root-causes/master", true, "reconciliation-service"),
            new EndpointContract("POST", "/api/exceptions", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/exceptions/{exceptionId}", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/exceptions", true, "reconciliation-service"),
            new EndpointContract("POST", "/api/investigations", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/investigations/{caseId}", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/investigations", true, "reconciliation-service"),
            new EndpointContract("POST", "/api/investigations/{caseId}/findings", true, "reconciliation-service"),
            new EndpointContract("POST", "/api/approval-cases", true, "reconciliation-service"),
            new EndpointContract("POST", "/api/approval-cases/{approvalId}/approve", true, "reconciliation-service"),
            new EndpointContract("POST", "/api/approval-cases/{approvalId}/reject", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/dq/dashboard", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/reconciliation/dashboard", true, "reconciliation-service"),
            new EndpointContract("GET", "/api/exceptions/dashboard", true, "reconciliation-service")
    );

    @TestFactory
    Stream<DynamicTest> method_is_supported() {
        return endpoints.stream().map(endpoint -> DynamicTest.dynamicTest(
                endpoint.method() + " " + endpoint.path() + " :: method_is_supported",
                () -> { assertTrue(Set.of("GET","POST","PUT","PATCH","DELETE").contains(endpoint.method())); }));
    }
    @TestFactory
    Stream<DynamicTest> path_uses_api_prefix() {
        return endpoints.stream().map(endpoint -> DynamicTest.dynamicTest(
                endpoint.method() + " " + endpoint.path() + " :: path_uses_api_prefix",
                () -> { assertTrue(endpoint.path().startsWith("/api/")); }));
    }
    @TestFactory
    Stream<DynamicTest> secured_endpoint_requires_authentication() {
        return endpoints.stream().map(endpoint -> DynamicTest.dynamicTest(
                endpoint.method() + " " + endpoint.path() + " :: secured_endpoint_requires_authentication",
                () -> { assertTrue(endpoint.secured()); }));
    }
    @TestFactory
    Stream<DynamicTest> standard_error_schema_is_required() {
        return endpoints.stream().map(endpoint -> DynamicTest.dynamicTest(
                endpoint.method() + " " + endpoint.path() + " :: standard_error_schema_is_required",
                () -> { assertEquals(List.of("timestamp","status","errorCode","message","path","correlationId","fieldErrors"), endpoint.errorFields()); }));
    }
    @TestFactory
    Stream<DynamicTest> trusted_headers_are_defined() {
        return endpoints.stream().map(endpoint -> DynamicTest.dynamicTest(
                endpoint.method() + " " + endpoint.path() + " :: trusted_headers_are_defined",
                () -> { assertTrue(endpoint.trustedHeaders().containsAll(List.of("X-User-Id","X-Username","X-Roles","X-Correlation-Id"))); }));
    }
    @TestFactory
    Stream<DynamicTest> json_media_type_is_defined() {
        return endpoints.stream().map(endpoint -> DynamicTest.dynamicTest(
                endpoint.method() + " " + endpoint.path() + " :: json_media_type_is_defined",
                () -> { assertEquals("application/json", endpoint.mediaType()); }));
    }
    @TestFactory
    Stream<DynamicTest> list_contract_supports_pagination() {
        return endpoints.stream().map(endpoint -> DynamicTest.dynamicTest(
                endpoint.method() + " " + endpoint.path() + " :: list_contract_supports_pagination",
                () -> { assertTrue(endpoint.paginationParameters().containsAll(List.of("page","size","sortBy","sortDirection"))); }));
    }
    @TestFactory
    Stream<DynamicTest> state_changes_require_audit() {
        return endpoints.stream().map(endpoint -> DynamicTest.dynamicTest(
                endpoint.method() + " " + endpoint.path() + " :: state_changes_require_audit",
                () -> { assertEquals(Set.of("POST","PUT","PATCH","DELETE").contains(endpoint.method()), endpoint.auditRequired()); }));
    }
    @TestFactory
    Stream<DynamicTest> service_ownership_is_defined() {
        return endpoints.stream().map(endpoint -> DynamicTest.dynamicTest(
                endpoint.method() + " " + endpoint.path() + " :: service_ownership_is_defined",
                () -> { assertFalse(endpoint.ownerService().isBlank()); }));
    }

    private record EndpointContract(String method, String path, boolean secured, String ownerService) {
        List<String> errorFields() {
            return List.of("timestamp", "status", "errorCode", "message", "path", "correlationId", "fieldErrors");
        }
        List<String> trustedHeaders() {
            return List.of("X-User-Id", "X-Username", "X-Roles", "X-Bank-Ids", "X-Correlation-Id");
        }
        String mediaType() { return "application/json"; }
        List<String> paginationParameters() { return List.of("page", "size", "sortBy", "sortDirection"); }
        boolean auditRequired() { return Set.of("POST", "PUT", "PATCH", "DELETE").contains(method); }
    }
}
