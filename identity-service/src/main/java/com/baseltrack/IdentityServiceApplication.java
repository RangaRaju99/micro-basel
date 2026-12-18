package com.baseltrack;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Profiles;
import org.springframework.scheduling.annotation.EnableScheduling;
/**
 * Bootstraps the Identity & Access Service application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Configures and starts the Spring Boot application context.
 */
@SpringBootApplication @EnableFeignClients @EnableScheduling
@Slf4j
public class IdentityServiceApplication {
 public static void main(String[] args){
  ConfigurableApplicationContext context=SpringApplication.run(IdentityServiceApplication.class,args);
  if(context.getEnvironment().acceptsProfiles(Profiles.of("remote-development-bootstrap"))){
   System.exit(SpringApplication.exit(context));
   return;
  }
  log.info("APPLICATION_STARTED application=identity-service");
 }
}
