package com.baseltrack;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;
@SpringBootApplication @EnableEurekaServer
@Slf4j
public class EurekaServerApplication {
 public static void main(String[] args){SpringApplication.run(EurekaServerApplication.class,args);log.info("APPLICATION_STARTED application=eureka-server");}
}
