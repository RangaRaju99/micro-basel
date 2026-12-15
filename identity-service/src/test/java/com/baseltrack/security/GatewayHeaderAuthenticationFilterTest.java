package com.baseltrack.security;

import com.baseltrack.util.HeaderConstants;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GatewayHeaderAuthenticationFilterTest {
    private final InternalRequestSigner signer = mock(InternalRequestSigner.class);
    private final GatewayHeaderAuthenticationFilter filter =
            new GatewayHeaderAuthenticationFilter(signer, "identity-service");

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
        MDC.clear();
    }

    @Test
    void signedIdentityHeadersBecomeAuthoritiesOnlyForTheDurationOfTheRequest() throws Exception {
        MockHttpServletRequest request = request();
        request.addHeader(HeaderConstants.USER_ID, "42");
        request.addHeader(HeaderConstants.USERNAME, "analyst");
        request.addHeader(HeaderConstants.SESSION_ID, "session-1");
        request.addHeader(HeaderConstants.ROLES, "Risk Analyst,ROLE_AUDITOR");
        request.addHeader(HeaderConstants.PERMISSIONS, "REPORT_READ, CALCULATION_EXECUTE");
        request.addHeader(HeaderConstants.BANK_IDS, "7, 8");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MDC.put("employeeId", "outer-context");
        FilterChain chain = (actualRequest, actualResponse) -> {
            assertEquals("42", MDC.get("employeeId"));
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            GatewayPrincipal principal = (GatewayPrincipal) authentication.getPrincipal();
            assertEquals("42", principal.userId());
            assertEquals("analyst", principal.username());
            assertEquals("session-1", principal.sessionId());
            assertEquals(2, principal.bankIds().size());
            assertTrue(authentication.getAuthorities().stream()
                    .anyMatch(authority -> "ROLE_Risk Analyst".equals(authority.getAuthority())));
            assertTrue(authentication.getAuthorities().stream()
                    .anyMatch(authority -> "ROLE_AUDITOR".equals(authority.getAuthority())));
            assertTrue(authentication.getAuthorities().stream()
                    .anyMatch(authority -> "REPORT_READ".equals(authority.getAuthority())));
            assertTrue(authentication.getAuthorities().stream()
                    .anyMatch(authority -> "CALCULATION_EXECUTE".equals(authority.getAuthority())));
        };

        filter.doFilter(request, response, chain);

        verify(signer).verify(request, "identity-service");
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals("outer-context", MDC.get("employeeId"));
        assertEquals(200, response.getStatus());
    }

    @Test
    void missingRequiredIdentityOrRolesIsRejected() throws Exception {
        MockHttpServletResponse missingIdentityResponse = new MockHttpServletResponse();
        filter.doFilter(request(), missingIdentityResponse, (request, response) -> fail("chain must not continue"));
        assertEquals(401, missingIdentityResponse.getStatus());

        MockHttpServletRequest missingRoles = request();
        missingRoles.addHeader(HeaderConstants.USER_ID, "42");
        missingRoles.addHeader(HeaderConstants.USERNAME, "analyst");
        missingRoles.addHeader(HeaderConstants.SESSION_ID, "session-1");
        MockHttpServletResponse missingRolesResponse = new MockHttpServletResponse();
        filter.doFilter(missingRoles, missingRolesResponse, (request, response) -> fail("chain must not continue"));
        assertEquals(401, missingRolesResponse.getStatus());
        verify(signer, times(2)).verify(any(), eq("identity-service"));
    }

    @Test
    void servicePrincipalDoesNotAppearAsAnEmployeeInMdc() throws Exception {
        MockHttpServletRequest request = request();
        request.addHeader(HeaderConstants.USER_ID, "service:configuration-service");
        request.addHeader(HeaderConstants.USERNAME, "configuration-service");
        request.addHeader(HeaderConstants.SESSION_ID, "service:configuration-service");
        request.addHeader(HeaderConstants.ROLES, "ROLE_SERVICE");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MDC.put("employeeId", "outer-context");

        filter.doFilter(request, response, (actualRequest, actualResponse) ->
                assertNull(MDC.get("employeeId")));

        assertEquals("outer-context", MDC.get("employeeId"));
        assertEquals(200, response.getStatus());
    }

    @Test
    void onlyHealthActuatorBypassesInternalSignatureVerification() throws Exception {
        MockHttpServletResponse actuatorResponse = new MockHttpServletResponse();
        filter.doFilter(request("GET", "/actuator/health"), actuatorResponse,
                (request, response) -> assertNull(SecurityContextHolder.getContext().getAuthentication()));
        MockHttpServletResponse loginResponse = new MockHttpServletResponse();
        filter.doFilter(request("POST", "/api/auth/login"), loginResponse,
                (request, response) -> fail("unsigned login must not continue"));
        MockHttpServletResponse protectedAuthResponse = new MockHttpServletResponse();
        filter.doFilter(request("GET", "/api/auth/login"), protectedAuthResponse,
                (request, response) -> fail("protected login route must not continue"));

        verify(signer, times(2)).verify(any(), eq("identity-service"));
        assertEquals(200, actuatorResponse.getStatus());
        assertEquals(401, loginResponse.getStatus());
        assertEquals(401, protectedAuthResponse.getStatus());
    }

    @Test
    void directOpenApiAndSwaggerRequestsRequireGatewaySignature() throws Exception {
        MockHttpServletResponse openApiResponse = new MockHttpServletResponse();
        filter.doFilter(request("GET", "/v3/api-docs"), openApiResponse,
                (request, response) -> fail("unsigned OpenAPI request must not continue"));
        MockHttpServletResponse swaggerResponse = new MockHttpServletResponse();
        filter.doFilter(request("GET", "/swagger-ui/index.html"), swaggerResponse,
                (request, response) -> fail("unsigned Swagger UI request must not continue"));

        assertEquals(401, openApiResponse.getStatus());
        assertEquals(401, swaggerResponse.getStatus());
        verify(signer, times(2)).verify(any(), eq("identity-service"));
    }

    @Test
    void directPublicAuthenticationRequestsRequireGatewaySignature() throws Exception {
        for (String path : new String[] {
                "/api/auth/login",
                "/api/auth/login/password",
                "/api/auth/login/otp",
                "/api/auth/forgot-password/verify"}) {
            MockHttpServletResponse response = new MockHttpServletResponse();
            filter.doFilter(request("POST", path), response,
                    (request, actualResponse) -> fail("unsigned authentication request must not continue"));
            assertEquals(401, response.getStatus(), path);
        }

        verify(signer, times(4)).verify(any(), eq("identity-service"));
    }

    @Test
    void gatewaySignedPublicLoginGetsOnlyTheSyntheticServicePrincipal() throws Exception {
        MockHttpServletRequest request = request("POST", "/api/auth/login");
        request.addHeader(HeaderConstants.USER_ID, "service:api-gateway");
        request.addHeader(HeaderConstants.USERNAME, "api-gateway");
        request.addHeader(HeaderConstants.SESSION_ID, "openapi");
        request.addHeader(HeaderConstants.ROLES, "ROLE_SERVICE");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (actualRequest, actualResponse) -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            GatewayPrincipal principal = (GatewayPrincipal) authentication.getPrincipal();
            assertEquals("service:api-gateway", principal.userId());
            assertTrue(authentication.getAuthorities().stream()
                    .anyMatch(authority -> "ROLE_SERVICE".equals(authority.getAuthority())));
        });

        verify(signer).verify(request, "identity-service");
        assertEquals(200, response.getStatus());
    }

    private static MockHttpServletRequest request() {
        return request("GET", "/api/test");
    }

    private static MockHttpServletRequest request(String method, String path) {
        MockHttpServletRequest request = new MockHttpServletRequest(method, path);
        request.setRequestURI(path);
        return request;
    }
}
