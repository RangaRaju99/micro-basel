package com.baseltrack;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.cloud.openfeign.EnableFeignClients;
/**
 * Bootstraps the Basel IV Calculation Service application.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Configures and starts the Spring Boot application context.
 */
@SpringBootApplication @EnableFeignClients
@Slf4j
public class CalculationServiceApplication {
 public static void main(String[] args){SpringApplication.run(CalculationServiceApplication.class,args);log.info("APPLICATION_STARTED application=calculation-service");}
}
