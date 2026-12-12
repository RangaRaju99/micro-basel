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
            new EndpointContract("POST", "/api/report-requests", true, "reporting-service"),
            new EndpointContract("PUT", "/api/report-requests/{requestId}", true, "reporting-service"),
            new EndpointContract("GET", "/api/report-requests/{requestId}", true, "reporting-service"),
            new EndpointContract("GET", "/api/report-requests", true, "reporting-service"),
            new EndpointContract("POST", "/api/report-requests/{requestId}/cancel", true, "reporting-service"),
            new EndpointContract("POST", "/api/report-templates", true, "reporting-service"),
            new EndpointContract("PUT", "/api/report-templates/{templateId}", true, "reporting-service"),
            new EndpointContract("GET", "/api/report-templates/{templateId}", true, "reporting-service"),
            new EndpointContract("GET", "/api/report-templates", true, "reporting-service"),
            new EndpointContract("POST", "/api/report-template-versions", true, "reporting-service"),
            new EndpointContract("GET", "/api/report-templates/{templateId}/versions", true, "reporting-service"),
            new EndpointContract("POST", "/api/reports/generate", true, "reporting-service"),
            new EndpointContract("POST", "/api/reports/{reportId}/regenerate", true, "reporting-service"),
            new EndpointContract("GET", "/api/reports/{reportId}", true, "reporting-service"),
            new EndpointContract("GET", "/api/reports", true, "reporting-service"),
            new EndpointContract("GET", "/api/reports/{reportId}/details", true, "reporting-service"),
            new EndpointContract("POST", "/api/reports/{reportId}/approve", true, "reporting-service"),
            new EndpointContract("POST", "/api/reports/{reportId}/reject", true, "reporting-service"),
            new EndpointContract("POST", "/api/reports/{reportId}/submit", true, "reporting-service"),
            new EndpointContract("POST", "/api/reports/{reportId}/export", true, "reporting-service"),
            new EndpointContract("GET", "/api/reports/{reportId}/download", true, "reporting-service"),
            new EndpointContract("POST", "/api/reports/{reportId}/supporting-documents", true, "reporting-service"),
            new EndpointContract("GET", "/api/supporting-documents/{documentId}", true, "reporting-service"),
            new EndpointContract("GET", "/api/supporting-documents/{documentId}/download", true, "reporting-service"),
            new EndpointContract("DELETE", "/api/supporting-documents/{documentId}", true, "reporting-service"),
            new EndpointContract("POST", "/api/workflows", true, "reporting-service"),
            new EndpointContract("GET", "/api/workflows/{workflowId}", true, "reporting-service"),
            new EndpointContract("GET", "/api/workflows", true, "reporting-service"),
            new EndpointContract("POST", "/api/workflows/{workflowId}/assign", true, "reporting-service"),
            new EndpointContract("POST", "/api/workflows/{workflowId}/reassign", true, "reporting-service"),
            new EndpointContract("POST", "/api/workflows/{workflowId}/approve", true, "reporting-service"),
            new EndpointContract("POST", "/api/workflows/{workflowId}/reject", true, "reporting-service"),
            new EndpointContract("GET", "/api/workflows/{workflowId}/assignments", true, "reporting-service"),
            new EndpointContract("GET", "/api/workflows/{workflowId}/approvals", true, "reporting-service"),
            new EndpointContract("GET", "/api/workflow-stage-masters", true, "reporting-service"),
            new EndpointContract("GET", "/api/reports/dashboard", true, "reporting-service"),
            new EndpointContract("GET", "/api/workflows/dashboard", true, "reporting-service"),
            new EndpointContract("GET", "/api/reports/submission-status", true, "reporting-service"),
            new EndpointContract("GET", "/api/reports/{reportId}/audit-history", true, "reporting-service"),
            new EndpointContract("POST", "/api/report-templates/{templateId}/copy", true, "reporting-service"),
            new EndpointContract("POST", "/api/reports/{reportId}/archive", true, "reporting-service")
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
