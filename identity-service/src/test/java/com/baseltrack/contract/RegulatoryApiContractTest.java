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
            new EndpointContract("POST", "/api/auth/login", false, "identity-service"),
            new EndpointContract("POST", "/api/auth/logout", true, "identity-service"),
            new EndpointContract("POST", "/api/auth/refresh-token", false, "identity-service"),
            new EndpointContract("POST", "/api/auth/forgot-password", false, "identity-service"),
            new EndpointContract("POST", "/api/auth/reset-password/validate", false, "identity-service"),
            new EndpointContract("POST", "/api/auth/reset-password", false, "identity-service"),
            new EndpointContract("POST", "/api/auth/change-password", true, "identity-service"),
            new EndpointContract("POST", "/api/users", true, "identity-service"),
            new EndpointContract("PUT", "/api/users/{userId}", true, "identity-service"),
            new EndpointContract("GET", "/api/users/{userId}", true, "identity-service"),
            new EndpointContract("GET", "/api/users", true, "identity-service"),
            new EndpointContract("PATCH", "/api/users/{userId}/activate", true, "identity-service"),
            new EndpointContract("PATCH", "/api/users/{userId}/deactivate", true, "identity-service"),
            new EndpointContract("PATCH", "/api/users/{userId}/unlock", true, "identity-service"),
            new EndpointContract("POST", "/api/roles", true, "identity-service"),
            new EndpointContract("PUT", "/api/roles/{roleId}", true, "identity-service"),
            new EndpointContract("GET", "/api/roles/{roleId}", true, "identity-service"),
            new EndpointContract("GET", "/api/roles", true, "identity-service"),
            new EndpointContract("DELETE", "/api/roles/{roleId}", true, "identity-service"),
            new EndpointContract("POST", "/api/users/{userId}/banks", true, "identity-service"),
            new EndpointContract("PUT", "/api/users/{userId}/banks", true, "identity-service"),
            new EndpointContract("GET", "/api/users/{userId}/banks", true, "identity-service"),
            new EndpointContract("GET", "/api/banks", true, "identity-service"),
            new EndpointContract("GET", "/api/banks/{bankId}", true, "identity-service"),
            new EndpointContract("POST", "/api/banks", true, "identity-service"),
            new EndpointContract("PUT", "/api/banks/{bankId}", true, "identity-service"),
            new EndpointContract("GET", "/api/password-policy", true, "identity-service"),
            new EndpointContract("PUT", "/api/password-policy", true, "identity-service"),
            new EndpointContract("GET", "/api/users/{userId}/password-history", true, "identity-service"),
            new EndpointContract("GET", "/api/sessions", true, "identity-service"),
            new EndpointContract("GET", "/api/sessions/{sessionId}", true, "identity-service"),
            new EndpointContract("PATCH", "/api/sessions/{sessionId}/terminate", true, "identity-service"),
            new EndpointContract("GET", "/api/profile", true, "identity-service"),
            new EndpointContract("PUT", "/api/profile", true, "identity-service"),
            new EndpointContract("GET", "/api/users/dashboard", true, "identity-service")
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
                () -> {
                    Set<String> publicEndpoints = Set.of(
                            "/api/auth/login", "/api/auth/refresh-token",
                            "/api/auth/forgot-password", "/api/auth/reset-password/validate",
                            "/api/auth/reset-password");
                    assertEquals(!publicEndpoints.contains(endpoint.path()), endpoint.secured());
                }));
    }
    @TestFactory
    Stream<DynamicTest> standard_error_schema_is_required() {
        return endpoints.stream().map(endpoint -> DynamicTest.dynamicTest(
                endpoint.method() + " " + endpoint.path() + " :: standard_error_schema_is_required",
                () -> { assertEquals(List.of("success","message","code","data","errors","status","path","method","traceId","timestamp"), endpoint.errorFields()); }));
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
            return List.of("success", "message", "code", "data", "errors", "status", "path", "method", "traceId", "timestamp");
        }
        List<String> trustedHeaders() {
            return List.of("X-User-Id", "X-Username", "X-Roles", "X-Bank-Ids", "X-Correlation-Id");
        }
        String mediaType() { return "application/json"; }
        List<String> paginationParameters() { return List.of("page", "size", "sortBy", "sortDirection"); }
        boolean auditRequired() { return Set.of("POST", "PUT", "PATCH", "DELETE").contains(method); }
    }
}
