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
            new GatewayHeaderAuthenticationFilter(signer, "reconciliation-service");

    @AfterEach
    void clearContext() { SecurityContextHolder.clearContext(); }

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
            assertTrue(authentication.getAuthorities().stream().anyMatch(a -> "ROLE_Risk Analyst".equals(a.getAuthority())));
            assertTrue(authentication.getAuthorities().stream().anyMatch(a -> "ROLE_AUDITOR".equals(a.getAuthority())));
            assertTrue(authentication.getAuthorities().stream().anyMatch(a -> "REPORT_READ".equals(a.getAuthority())));
            assertTrue(authentication.getAuthorities().stream().anyMatch(a -> "CALCULATION_EXECUTE".equals(a.getAuthority())));
        };
        filter.doFilter(request, response, chain);
        verify(signer).verify(request, "reconciliation-service");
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
        verify(signer, times(2)).verify(any(), eq("reconciliation-service"));
    }

    @Test
    void onlyOperationalDocsArePublicAndAuthenticationPathsRequireTrustedHeaders() throws Exception {
        MockHttpServletResponse actuator = new MockHttpServletResponse();
        filter.doFilter(request("GET", "/actuator/health"), actuator,
                (request, response) -> assertNull(SecurityContextHolder.getContext().getAuthentication()));
        MockHttpServletResponse publicLogin = new MockHttpServletResponse();
        filter.doFilter(request("POST", "/api/auth/login"), publicLogin,
                (request, response) -> assertNull(SecurityContextHolder.getContext().getAuthentication()));
        MockHttpServletResponse protectedGet = new MockHttpServletResponse();
        filter.doFilter(request("GET", "/api/auth/login"), protectedGet,
                (request, response) -> assertNull(SecurityContextHolder.getContext().getAuthentication()));
        verify(signer, times(2)).verify(any(), eq("reconciliation-service"));
        assertEquals(200, actuator.getStatus());
        assertEquals(401, publicLogin.getStatus());
        assertEquals(401, protectedGet.getStatus());
    }

    private static MockHttpServletRequest request() { return request("GET", "/api/test"); }
    private static MockHttpServletRequest request(String method, String path) {
        MockHttpServletRequest request = new MockHttpServletRequest(method, path);
        request.setRequestURI(path);
        return request;
    }
}
