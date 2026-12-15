package com.baseltrack;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.cloud.openfeign.EnableFeignClients;
@SpringBootApplication @EnableFeignClients
@Slf4j
public class ConfigurationServiceApplication {
 public static void main(String[] args){SpringApplication.run(ConfigurationServiceApplication.class,args);log.info("APPLICATION_STARTED application=configuration-service");}
}
