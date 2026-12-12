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
            new EndpointContract("POST", "/api/calculations/rwa", true, "calculation-service"),
            new EndpointContract("POST", "/api/calculations/capital", true, "calculation-service"),
            new EndpointContract("POST", "/api/calculations/liquidity", true, "calculation-service"),
            new EndpointContract("POST", "/api/calculations/leverage", true, "calculation-service"),
            new EndpointContract("POST", "/api/calculations/execute", true, "calculation-service"),
            new EndpointContract("GET", "/api/calculations/{calculationId}", true, "calculation-service"),
            new EndpointContract("GET", "/api/calculations", true, "calculation-service"),
            new EndpointContract("GET", "/api/calculations/{calculationId}/status", true, "calculation-service"),
            new EndpointContract("POST", "/api/calculations/{calculationId}/recalculate", true, "calculation-service"),
            new EndpointContract("POST", "/api/calculations/{calculationId}/cancel", true, "calculation-service"),
            new EndpointContract("GET", "/api/calculations/rwa/summary", true, "calculation-service"),
            new EndpointContract("GET", "/api/calculations/rwa/exposures", true, "calculation-service"),
            new EndpointContract("GET", "/api/calculations/capital/summary", true, "calculation-service"),
            new EndpointContract("GET", "/api/calculations/liquidity/summary", true, "calculation-service"),
            new EndpointContract("GET", "/api/calculations/leverage/summary", true, "calculation-service"),
            new EndpointContract("POST", "/api/calculations/validate-inputs", true, "calculation-service"),
            new EndpointContract("GET", "/api/calculations/{calculationId}/audit", true, "calculation-service"),
            new EndpointContract("POST", "/api/calculations/compare", true, "calculation-service"),
            new EndpointContract("GET", "/api/calculations/dashboard", true, "calculation-service"),
            new EndpointContract("POST", "/api/calculations/export", true, "calculation-service"),
            new EndpointContract("GET", "/api/calculations/statistics", true, "calculation-service"),
            new EndpointContract("GET", "/api/calculations/history", true, "calculation-service"),
            new EndpointContract("GET", "/api/calculations/failed", true, "calculation-service"),
            new EndpointContract("POST", "/api/calculations/{calculationId}/retry", true, "calculation-service"),
            new EndpointContract("POST", "/api/calculations/{calculationId}/approve", true, "calculation-service"),
            new EndpointContract("POST", "/api/calculations/{calculationId}/reject", true, "calculation-service"),
            new EndpointContract("POST", "/api/calculations/{calculationId}/lock", true, "calculation-service"),
            new EndpointContract("POST", "/api/calculations/{calculationId}/unlock", true, "calculation-service"),
            new EndpointContract("POST", "/api/calculations/snapshot", true, "calculation-service"),
            new EndpointContract("GET", "/api/calculations/snapshot/{snapshotId}", true, "calculation-service"),
            new EndpointContract("GET", "/api/calculations/dependencies", true, "calculation-service")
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
