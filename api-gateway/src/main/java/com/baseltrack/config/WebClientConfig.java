package com.baseltrack.config;

import org.springframework.cloud.client.loadbalancer.reactive.ReactorLoadBalancerExchangeFilterFunction;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {
    @Bean
    WebClient.Builder loadBalancedWebClientBuilder(
            ReactorLoadBalancerExchangeFilterFunction loadBalancer) {
        return WebClient.builder().filter(loadBalancer);
    }
}
