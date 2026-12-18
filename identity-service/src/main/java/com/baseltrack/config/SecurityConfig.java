package com.baseltrack.config;
import com.baseltrack.security.GatewayHeaderAuthenticationFilter;
import com.baseltrack.security.SecurityErrorHandler;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
/**
 * Configures security runtime behavior and integrations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Declares the framework and integration components used by the module.
 */
@Configuration @EnableMethodSecurity
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder(12);}
 @Bean @ConditionalOnWebApplication(type=ConditionalOnWebApplication.Type.SERVLET)
 SecurityFilterChain chain(HttpSecurity h,GatewayHeaderAuthenticationFilter f,SecurityErrorHandler errors)throws Exception{
  return h.exceptionHandling(e->e.authenticationEntryPoint(errors).accessDeniedHandler(errors)).csrf(c->c.disable()).httpBasic(b->b.disable()).formLogin(x->x.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).authorizeHttpRequests(a->a.requestMatchers("/actuator/health","/actuator/health/**","/actuator/info","/v3/api-docs/**","/swagger-ui.html","/swagger-ui/**").permitAll().requestMatchers(HttpMethod.POST,"/api/auth/login","/api/auth/login/password","/api/auth/login/otp","/api/auth/refresh-token","/api/auth/forgot-password","/api/auth/forgot-password/verify","/api/auth/reset-password/validate","/api/auth/reset-password").permitAll().requestMatchers("/internal/**").authenticated().anyRequest().authenticated()).addFilterBefore(f,UsernamePasswordAuthenticationFilter.class).build();
 }
}
