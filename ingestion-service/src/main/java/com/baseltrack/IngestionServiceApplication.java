package com.baseltrack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;
@SpringBootApplication @EnableFeignClients @EnableScheduling
public class IngestionServiceApplication {
 private static final Logger log=LoggerFactory.getLogger(IngestionServiceApplication.class);
 public static void main(String[] args){SpringApplication.run(IngestionServiceApplication.class,args);log.info("APPLICATION_STARTED application=ingestion-service");}
}
