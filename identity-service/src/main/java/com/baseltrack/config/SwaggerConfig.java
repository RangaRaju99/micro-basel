package com.baseltrack.config;

import com.baseltrack.util.HeaderConstants;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Configures swagger runtime behavior and integrations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Declares the framework and integration components used by the module.
 */
@Configuration
public class SwaggerConfig {
    private static final String BEARER_AUTH = "bearerAuth";
    private static final Set<String> TRUSTED_HEADERS = Set.of(
            HeaderConstants.USER_ID,
            HeaderConstants.USERNAME,
            HeaderConstants.ROLES,
            HeaderConstants.PERMISSIONS,
            HeaderConstants.BANK_IDS,
            HeaderConstants.SESSION_ID,
            HeaderConstants.CALLER_SERVICE,
            HeaderConstants.INTERNAL_TARGET,
            HeaderConstants.INTERNAL_TIMESTAMP,
            HeaderConstants.INTERNAL_NONCE,
            HeaderConstants.INTERNAL_SIGNATURE);
    private static final Set<String> PUBLIC_AUTH_PATHS = Set.of(
            "/api/auth/login",
            "/api/auth/login/password",
            "/api/auth/login/otp",
            "/api/auth/refresh-token",
            "/api/auth/forgot-password",
            "/api/auth/forgot-password/verify",
            "/api/auth/reset-password/validate",
            "/api/auth/reset-password");

    @Bean
    OpenAPI api() {
        return new OpenAPI()
                .info(new Info().title("Identity Service API").version("1.0.0"))
                .addServersItem(new Server().url("/").description("API Gateway"))
                .components(new Components().addSecuritySchemes(BEARER_AUTH,
                        new SecurityScheme().type(SecurityScheme.Type.HTTP)
                                .scheme("bearer").bearerFormat("JWT")));
    }

    @Bean
    OpenApiCustomizer bearerSecurityCustomizer() {
        return openApi -> {
            if (openApi.getPaths() == null) {
                return;
            }
            openApi.getPaths().forEach((path, pathItem) ->
                    pathItem.readOperationsMap().forEach((method, operation) -> {
                            operation.setParameters(withoutTrustedHeaders(operation.getParameters()));
                            operation.setSecurity(isPublic(method, path)
                                    ? List.of()
                                    : List.of(new SecurityRequirement().addList(BEARER_AUTH)));
                    }));
        };
    }

    private static List<Parameter> withoutTrustedHeaders(List<Parameter> parameters) {
        if (parameters == null) {
            return null;
        }
        return parameters.stream()
                .filter(parameter -> parameter == null
                            || parameter.getName() == null
                            || !"header".equalsIgnoreCase(parameter.getIn())
                            || !TRUSTED_HEADERS.contains(parameter.getName()))
                .collect(Collectors.toList());
    }

    private boolean isPublic(PathItem.HttpMethod method, String path) {
        return method == PathItem.HttpMethod.POST && PUBLIC_AUTH_PATHS.contains(path);
    }
}
