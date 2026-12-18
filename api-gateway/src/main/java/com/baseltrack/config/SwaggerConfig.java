package com.baseltrack.config;
import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.*;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.*;
/**
 * Configures swagger runtime behavior and integrations.
 *
 * Module: API Gateway
 *
 * Module Owner(s): Not specified in the provided ownership matrix
 *
 * Responsibilities:
 * - Declares the framework and integration components used by the module.
 */
@Configuration
public class SwaggerConfig {
 @Bean OpenAPI api(){
  return new OpenAPI()
   .info(new Info().title("BaselTrack API Gateway").description("Centralized API documentation for BaselTrack").version("1.0.0"))
   .addServersItem(new Server().url("/").description("API Gateway"))
   .components(new Components().addSecuritySchemes("bearerAuth",
    new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
 }
}
