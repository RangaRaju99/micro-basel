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
        OpenAPI openApi = new OpenAPI().paths(new Paths().addPathItem(
                "/api/data-submissions", new PathItem().get(new Operation())));

        new SwaggerConfig().bearerSecurityCustomizer().customise(openApi);

        var security = openApi.getPaths().get("/api/data-submissions").getGet().getSecurity();
        assertNotNull(security);
        assertEquals(1, security.size());
        assertTrue(security.get(0).containsKey("bearerAuth"));
    }

    @Test
    void hidesTrustedHeadersButKeepsCorrelationId() {
        Operation operation = new Operation().parameters(List.of(
                header(HeaderConstants.USER_ID),
                header(HeaderConstants.BANK_IDS),
                header(HeaderConstants.INTERNAL_SIGNATURE),
                header(HeaderConstants.CORRELATION_ID)));
        OpenAPI openApi = new OpenAPI().paths(new Paths().addPathItem(
                "/api/data-submissions", new PathItem().get(operation)));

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

    private static Parameter header(String name) {
        return new Parameter().name(name).in("header");
    }
}
