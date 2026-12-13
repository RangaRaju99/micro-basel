package com.baseltrack.config;

import com.baseltrack.util.HeaderConstants;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SwaggerConfigTest {
    @Test
    void protectedOperationsDeclareBearerAuth() {
        OpenAPI openApi = new OpenAPI().paths(new Paths()
                .addPathItem("/api/profile", new PathItem().get(new Operation()))
                .addPathItem("/api/auth/logout", new PathItem().post(new Operation())));

        new SwaggerConfig().bearerSecurityCustomizer().customise(openApi);

        assertBearer(openApi.getPaths().get("/api/profile").getGet());
        assertBearer(openApi.getPaths().get("/api/auth/logout").getPost());
    }

    @Test
    void approvedPublicAuthenticationOperationsHaveNoSecurityRequirement() {
        OpenAPI openApi = new OpenAPI().paths(new Paths()
                .addPathItem("/api/auth/login", new PathItem().post(new Operation()))
                .addPathItem("/api/auth/refresh-token", new PathItem().post(new Operation()))
                .addPathItem("/api/auth/forgot-password", new PathItem().post(new Operation()))
                .addPathItem("/api/auth/reset-password/validate", new PathItem().post(new Operation()))
                .addPathItem("/api/auth/reset-password", new PathItem().post(new Operation())));

        new SwaggerConfig().bearerSecurityCustomizer().customise(openApi);

        assertNoSecurity(openApi.getPaths().get("/api/auth/login").getPost());
        assertNoSecurity(openApi.getPaths().get("/api/auth/refresh-token").getPost());
        assertNoSecurity(openApi.getPaths().get("/api/auth/forgot-password").getPost());
        assertNoSecurity(openApi.getPaths().get("/api/auth/reset-password/validate").getPost());
        assertNoSecurity(openApi.getPaths().get("/api/auth/reset-password").getPost());
    }

    @Test
    void hidesTrustedHeadersButKeepsCorrelationId() {
        Operation operation = new Operation().parameters(List.of(
                header(HeaderConstants.USER_ID),
                header(HeaderConstants.BANK_IDS),
                header(HeaderConstants.INTERNAL_SIGNATURE),
                header(HeaderConstants.CORRELATION_ID)));
        OpenAPI openApi = new OpenAPI().paths(new Paths().addPathItem(
                "/api/profile", new PathItem().get(operation)));

        new SwaggerConfig().bearerSecurityCustomizer().customise(openApi);

        assertEquals(List.of(HeaderConstants.CORRELATION_ID), operation.getParameters().stream()
                .map(Parameter::getName)
                .toList());
    }

    @Test
    void declaresHttpBearerJwtScheme() {
        SecurityScheme scheme = new SwaggerConfig().api().getComponents()
                .getSecuritySchemes().get("bearerAuth");

        assertEquals(SecurityScheme.Type.HTTP, scheme.getType());
        assertEquals("bearer", scheme.getScheme());
        assertEquals("JWT", scheme.getBearerFormat());
    }

    private static void assertBearer(Operation operation) {
        assertNotNull(operation.getSecurity());
        assertEquals(1, operation.getSecurity().size());
        assertTrue(operation.getSecurity().get(0).containsKey("bearerAuth"));
    }

    private static void assertNoSecurity(Operation operation) {
        assertNotNull(operation.getSecurity());
        assertTrue(operation.getSecurity().isEmpty());
    }

    private static Parameter header(String name) {
        return new Parameter().name(name).in("header");
    }
}
