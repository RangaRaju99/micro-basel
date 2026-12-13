package com.baseltrack.config;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import static org.junit.jupiter.api.Assertions.*;
class SwaggerConfigTest {
 @Test void centralSwaggerUsesGatewayServerAndBearerScheme(){
  OpenAPI openApi=new SwaggerConfig().api();
  assertNotNull(openApi.getServers());
  assertEquals("/",openApi.getServers().get(0).getUrl());
  SecurityScheme scheme=openApi.getComponents().getSecuritySchemes().get("bearerAuth");
  assertEquals(SecurityScheme.Type.HTTP,scheme.getType());
  assertEquals("bearer",scheme.getScheme());
  assertEquals("JWT",scheme.getBearerFormat());
  assertEquals("BaselTrack API Gateway",openApi.getInfo().getTitle());
 }

 @Test void centralizedUiRegistersAllSevenGatewayDocuments() throws IOException {
  Properties properties=new Properties();
  try(InputStream input=getClass().getResourceAsStream("/application.properties")){
   assertNotNull(input);
   properties.load(input);
  }
  String[] services={"identity-service","configuration-service","ingestion-service",
   "reconciliation-service","calculation-service","reporting-service","notification-service"};
  for(int i=0;i<services.length;i++){
   assertEquals(services[i],properties.getProperty("springdoc.swagger-ui.urls["+i+"].name"));
   assertEquals("/"+services[i]+"/v3/api-docs",
    properties.getProperty("springdoc.swagger-ui.urls["+i+"].url"));
  }
 }
}
