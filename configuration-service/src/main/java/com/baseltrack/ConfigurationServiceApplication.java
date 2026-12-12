package com.baseltrack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.cloud.openfeign.EnableFeignClients;
@SpringBootApplication @EnableFeignClients
public class ConfigurationServiceApplication {
 private static final Logger log=LoggerFactory.getLogger(ConfigurationServiceApplication.class);
 public static void main(String[] args){SpringApplication.run(ConfigurationServiceApplication.class,args);log.info("APPLICATION_STARTED application=configuration-service");}
}
