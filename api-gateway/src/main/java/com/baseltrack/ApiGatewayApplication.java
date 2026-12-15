package com.baseltrack;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
@SpringBootApplication
@Slf4j
public class ApiGatewayApplication {
 public static void main(String[] args){SpringApplication.run(ApiGatewayApplication.class,args);log.info("APPLICATION_STARTED application=api-gateway");}
}
