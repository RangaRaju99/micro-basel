package com.baseltrack.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configures security runtime behavior and integrations.
 *
 * Module: Eureka Server
 *
 * Module Owner(s): Not specified in the provided ownership matrix
 *
 * Responsibilities:
 * - Declares the framework and integration components used by the module.
 */
@Configuration
public class SecurityConfig {
    @Bean
    @ConditionalOnProperty(name = "eureka.security.enabled", havingValue = "true")
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @ConditionalOnProperty(name = "eureka.security.enabled", havingValue = "true")
    UserDetailsService registryUsers(
            @Value("${eureka.security.username}") String username,
            @Value("${eureka.security.password}") String password,
            PasswordEncoder encoder) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalStateException("EUREKA_USERNAME and EUREKA_PASSWORD are required");
        }
        return new InMemoryUserDetailsManager(
                User.withUsername(username).password(encoder.encode(password)).roles("REGISTRY").build());
    }

    @Bean
    @ConditionalOnProperty(name = "eureka.security.enabled", havingValue = "false", matchIfMissing = true)
    UserDetailsService noLocalRegistryUsers() {
        return new InMemoryUserDetailsManager();
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            @Value("${eureka.security.enabled:false}") boolean securityEnabled) throws Exception {
        http.csrf(csrf -> csrf.ignoringRequestMatchers("/eureka/**"));
        if (securityEnabled) {
            http.authorizeHttpRequests(authorize -> authorize
                    .requestMatchers("/actuator/health", "/actuator/health/liveness",
                            "/actuator/health/readiness").permitAll()
                    .requestMatchers("/actuator/info").hasRole("REGISTRY")
                    .requestMatchers("/actuator/metrics", "/actuator/metrics/**").hasRole("REGISTRY")
                    .requestMatchers("/eureka/**").hasRole("REGISTRY")
                    .requestMatchers("/", "/lastn", "/dashboard/**").hasRole("REGISTRY")
                    .anyRequest().hasRole("REGISTRY"))
                    .httpBasic(Customizer.withDefaults());
        } else {
            http.authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll());
        }
        return http.build();
    }
}
