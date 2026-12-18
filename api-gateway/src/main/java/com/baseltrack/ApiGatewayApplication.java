package com.baseltrack;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
/**
 * Bootstraps the API Gateway application.
 *
 * Module: API Gateway
 *
 * Module Owner(s): Not specified in the provided ownership matrix
 *
 * Responsibilities:
 * - Configures and starts the Spring Boot application context.
 */
@SpringBootApplication
@Slf4j
public class ApiGatewayApplication {
 public static void main(String[] args){SpringApplication.run(ApiGatewayApplication.class,args);log.info("APPLICATION_STARTED application=api-gateway");}
}
