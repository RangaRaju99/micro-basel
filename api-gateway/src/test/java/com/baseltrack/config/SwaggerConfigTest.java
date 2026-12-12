package com.baseltrack.config;
import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SwaggerConfigTest {
 @Test void centralSwaggerUsesGatewayServerAndBearerScheme(){
  OpenAPI openApi=new SwaggerConfig().api();
  assertNotNull(openApi.getServers());
  assertEquals("/",openApi.getServers().get(0).getUrl());
  assertEquals("bearer",openApi.getComponents().getSecuritySchemes().get("bearerAuth").getScheme());
  assertEquals("BaselTrack API Gateway",openApi.getInfo().getTitle());
 }
}
