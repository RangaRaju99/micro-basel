package com.baseltrack.security;
import com.baseltrack.response.ApiResponse; import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.*; import org.springframework.http.*; import org.springframework.security.access.AccessDeniedException; import org.springframework.security.core.AuthenticationException; import org.springframework.security.web.*; import org.springframework.security.web.access.AccessDeniedHandler; import org.springframework.stereotype.Component;
import java.io.IOException;
/**
 * Enforces security error security or request-boundary behavior.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Applies authentication, authorization, trusted-context, or request checks at this boundary.
 */
@Component @lombok.extern.slf4j.Slf4j public class SecurityErrorHandler implements AuthenticationEntryPoint,AccessDeniedHandler {
 private final ObjectMapper mapper; public SecurityErrorHandler(ObjectMapper mapper){this.mapper=mapper;}
 @Override public void commence(HttpServletRequest r,HttpServletResponse s,AuthenticationException e)throws IOException{log.warn("AUTHENTICATION_REJECTED method={}",r.getMethod());write(r,s,HttpStatus.UNAUTHORIZED,"AUTHENTICATION_REQUIRED","Authentication is required");}
 @Override public void handle(HttpServletRequest r,HttpServletResponse s,AccessDeniedException e)throws IOException{log.warn("AUTHORIZATION_REJECTED method={}",r.getMethod());write(r,s,HttpStatus.FORBIDDEN,"ACCESS_DENIED","You do not have permission to access this resource");}
 private void write(HttpServletRequest r,HttpServletResponse s,HttpStatus status,String code,String message)throws IOException{s.setStatus(status.value());s.setContentType(MediaType.APPLICATION_JSON_VALUE);s.setHeader("Cache-Control","no-store");mapper.writeValue(s.getOutputStream(),new ApiResponse<>(false,message,code,null,null,status.value(),r.getRequestURI(),r.getMethod(),r.getHeader("X-Correlation-Id")));}
}
