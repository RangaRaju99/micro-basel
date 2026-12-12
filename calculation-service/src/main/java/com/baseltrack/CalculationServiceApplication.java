package com.baseltrack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.cloud.openfeign.EnableFeignClients;
@SpringBootApplication @EnableFeignClients
public class CalculationServiceApplication {
 private static final Logger log=LoggerFactory.getLogger(CalculationServiceApplication.class);
 public static void main(String[] args){SpringApplication.run(CalculationServiceApplication.class,args);log.info("APPLICATION_STARTED application=calculation-service");}
}
