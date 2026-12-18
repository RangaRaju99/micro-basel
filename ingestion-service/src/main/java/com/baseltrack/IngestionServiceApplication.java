package com.baseltrack;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;
/**
 * Bootstraps the Data Ingestion Service application.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Configures and starts the Spring Boot application context.
 */
@SpringBootApplication @EnableFeignClients @EnableScheduling
@Slf4j
public class IngestionServiceApplication {
 public static void main(String[] args){SpringApplication.run(IngestionServiceApplication.class,args);log.info("APPLICATION_STARTED application=ingestion-service");}
}
