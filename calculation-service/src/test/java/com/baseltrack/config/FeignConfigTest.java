package com.baseltrack.config;

import com.baseltrack.security.GatewayPrincipal;
import com.baseltrack.security.InternalRequestSigner;
import com.baseltrack.exception.BankAccessDeniedException;
import com.baseltrack.util.HeaderConstants;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import feign.Target;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Base64;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class FeignConfigTest {
    private RequestTemplate template;

    @BeforeEach
    void setUp() {
        GatewayPrincipal principal = new GatewayPrincipal(
                "42", "analyst", List.of("CALCULATION_ANALYST"),
                List.of("CALCULATION_READ", "CALCULATION_EXECUTE", "DQ_READ"),
                List.of("7", "8"), "session-1");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, List.of()));

        @SuppressWarnings("unchecked")
        Target<?> target = mock(Target.class);
        when(target.name()).thenReturn("reconciliation-service");
        template = mock(RequestTemplate.class);
        doReturn(target).when(template).feignTarget();
        when(template.method()).thenReturn("GET");
        when(template.url()).thenReturn("/api/dq/validated-risk-inputs");
        when(template.queryLine()).thenReturn("");
        when(template.headers()).thenReturn(Map.of(
                "X-Calculation-Bank-Scope", List.of("7"),
                HeaderConstants.USER_ID, List.of("untrusted")));
        when(template.header(anyString(), anyString())).thenReturn(template);
        when(template.removeHeader(anyString())).thenReturn(template);
    }

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void narrowsToAuthorizedBankAndReplacesUntrustedIdentityHeaders() {
        RequestInterceptor interceptor = new FeignConfig(signer(), "calculation-service").trustedHeaders();

        interceptor.apply(template);

        verify(template).header(HeaderConstants.BANK_IDS, "7");
        verify(template).header(HeaderConstants.USER_ID, "42");
        verify(template).removeHeader("X-Calculation-Bank-Scope");
        verify(template).removeHeader(HeaderConstants.INTERNAL_SIGNATURE);
        verify(template, never()).header(HeaderConstants.USER_ID, "untrusted");
    }

    @Test
    void refusesToNarrowTrustedHeadersToAnUnauthorizedBank() {
        when(template.headers()).thenReturn(Map.of("X-Calculation-Bank-Scope", List.of("999")));
        RequestInterceptor interceptor = new FeignConfig(signer(), "calculation-service").trustedHeaders();

        assertThrows(BankAccessDeniedException.class, () -> interceptor.apply(template));
        verify(template, never()).header(eq(HeaderConstants.BANK_IDS), anyString());
    }

    private static InternalRequestSigner signer() {
        String inbound = Base64.getEncoder().encodeToString(new byte[32]);
        byte[] outboundBytes = new byte[32];
        outboundBytes[0] = 1;
        String outbound = Base64.getEncoder().encodeToString(outboundBytes);
        return new InternalRequestSigner(inbound, outbound);
    }
}
