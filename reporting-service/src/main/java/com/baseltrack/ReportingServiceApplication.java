package com.baseltrack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.cloud.openfeign.EnableFeignClients;
@SpringBootApplication @EnableFeignClients
public class ReportingServiceApplication {
 private static final Logger log=LoggerFactory.getLogger(ReportingServiceApplication.class);
 public static void main(String[] args){SpringApplication.run(ReportingServiceApplication.class,args);log.info("APPLICATION_STARTED application=reporting-service");}
}
