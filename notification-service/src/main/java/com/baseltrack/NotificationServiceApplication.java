package com.baseltrack;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;
@SpringBootApplication @EnableFeignClients @EnableScheduling
@Slf4j
public class NotificationServiceApplication {
 public static void main(String[] args){SpringApplication.run(NotificationServiceApplication.class,args);log.info("APPLICATION_STARTED application=notification-service");}
}
