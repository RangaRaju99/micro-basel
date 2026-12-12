package com.baseltrack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
@SpringBootApplication
public class ApiGatewayApplication {
 private static final Logger log=LoggerFactory.getLogger(ApiGatewayApplication.class);
 public static void main(String[] args){SpringApplication.run(ApiGatewayApplication.class,args);log.info("APPLICATION_STARTED application=api-gateway");}
}
