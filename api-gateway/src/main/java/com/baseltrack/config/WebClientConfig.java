package com.baseltrack.config;

import org.springframework.cloud.client.loadbalancer.reactive.ReactorLoadBalancerExchangeFilterFunction;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Configures web client runtime behavior and integrations.
 *
 * Module: API Gateway
 *
 * Module Owner(s): Not specified in the provided ownership matrix
 *
 * Responsibilities:
 * - Declares the framework and integration components used by the module.
 */
@Configuration
public class WebClientConfig {
    @Bean
    WebClient.Builder loadBalancedWebClientBuilder(
            ReactorLoadBalancerExchangeFilterFunction loadBalancer) {
        return WebClient.builder().filter(loadBalancer);
    }
}
