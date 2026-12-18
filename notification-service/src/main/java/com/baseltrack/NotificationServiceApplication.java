package com.baseltrack;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;
/**
 * Bootstraps the Query & Notification Service application.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Configures and starts the Spring Boot application context.
 */
@SpringBootApplication @EnableFeignClients @EnableScheduling
@Slf4j
public class NotificationServiceApplication {
 public static void main(String[] args){SpringApplication.run(NotificationServiceApplication.class,args);log.info("APPLICATION_STARTED application=notification-service");}
}
