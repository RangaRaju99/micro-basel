package com.baseltrack.security;

import com.baseltrack.util.HeaderConstants;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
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
        FilterChain chain = (actualRequest, actualResponse) -> {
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
    void publicActuatorAndAuthenticationEndpointsBypassInternalSignatureVerification() throws Exception {
        MockHttpServletResponse actuatorResponse = new MockHttpServletResponse();
        filter.doFilter(request("GET", "/actuator/health"), actuatorResponse,
                (request, response) -> assertNull(SecurityContextHolder.getContext().getAuthentication()));
        MockHttpServletResponse loginResponse = new MockHttpServletResponse();
        filter.doFilter(request("POST", "/api/auth/login"), loginResponse,
                (request, response) -> assertNull(SecurityContextHolder.getContext().getAuthentication()));
        MockHttpServletResponse protectedAuthResponse = new MockHttpServletResponse();
        filter.doFilter(request("GET", "/api/auth/login"), protectedAuthResponse,
                (request, response) -> assertNull(SecurityContextHolder.getContext().getAuthentication()));

        verify(signer).verify(any(), eq("identity-service"));
        assertEquals(200, actuatorResponse.getStatus());
        assertEquals(200, loginResponse.getStatus());
        assertEquals(401, protectedAuthResponse.getStatus());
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
