package com.baseltrack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;
@SpringBootApplication @EnableFeignClients @EnableScheduling
public class IdentityServiceApplication {
 private static final Logger log=LoggerFactory.getLogger(IdentityServiceApplication.class);
 public static void main(String[] args){SpringApplication.run(IdentityServiceApplication.class,args);log.info("APPLICATION_STARTED application=identity-service");}
}
