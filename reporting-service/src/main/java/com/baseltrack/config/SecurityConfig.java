package com.baseltrack.config;import com.baseltrack.security.GatewayHeaderAuthenticationFilter;
import com.baseltrack.security.SecurityErrorHandler;import org.springframework.context.annotation.*;import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;import org.springframework.security.config.annotation.web.builders.HttpSecurity;import org.springframework.security.config.http.SessionCreationPolicy;import org.springframework.security.web.*;import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;/**
 * Configures trusted-request authentication and endpoint authorization.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Defines stateless security rules and registers the trusted internal-request authentication filter.
 */
@Configuration @EnableMethodSecurity public class SecurityConfig{@Bean SecurityFilterChain chain(HttpSecurity h,GatewayHeaderAuthenticationFilter f,SecurityErrorHandler errors)throws Exception{return h.exceptionHandling(e->e.authenticationEntryPoint(errors).accessDeniedHandler(errors)).csrf(c->c.disable()).httpBasic(b->b.disable()).formLogin(x->x.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).authorizeHttpRequests(a->a.requestMatchers("/actuator/health","/actuator/health/**","/actuator/info","/v3/api-docs/**","/swagger-ui.html","/swagger-ui/**").permitAll().anyRequest().authenticated()).addFilterBefore(f,UsernamePasswordAuthenticationFilter.class).build();}}
