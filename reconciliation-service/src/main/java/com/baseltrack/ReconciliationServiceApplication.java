package com.baseltrack;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.cloud.openfeign.EnableFeignClients;
/**
 * Bootstraps the Data Quality & Reconciliation Service application.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Configures and starts the Spring Boot application context.
 */
@SpringBootApplication @EnableFeignClients
@Slf4j
public class ReconciliationServiceApplication {
 public static void main(String[] args){SpringApplication.run(ReconciliationServiceApplication.class,args);log.info("APPLICATION_STARTED application=reconciliation-service");}
}
