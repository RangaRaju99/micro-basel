package com.baseltrack.client;

import com.baseltrack.security.TargetedInternalRequestSigner;
import com.baseltrack.util.HeaderConstants;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Base64;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class SessionVerificationClientTest {
    private static final String SECRET = Base64.getEncoder().encodeToString(
            "01234567890123456789012345678901".getBytes());

    @Test
    void signsIdentityAndSessionContextForIdentityServiceVerification() {
        AtomicReference<ClientRequest> captured = new AtomicReference<>();
        WebClient.Builder builder = WebClient.builder().exchangeFunction(request -> {
            captured.set(request);
            return Mono.just(ClientResponse.create(org.springframework.http.HttpStatus.OK)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .body("""
                            {"success":true,"status":200,"data":{"valid":true,"userId":1001,
                            "username":"EMP1001","sessionId":"82b41ba8-0c1e-4e31-bd7f-4f4aa2dc9078",
                            "role":"Super Admin","permissions":["PROFILE_READ"],"bankIds":["1"]}}
                            """)
                    .build());
        });
        SessionVerificationClient client = new SessionVerificationClient(
                "http://identity-service",
                signer(),
                builder,
                CircuitBreaker.ofDefaults("test-session-verification"),
                3000);

        StepVerifier.create(client.verify(
                        "1001", "EMP1001", "Super Admin", "PROFILE_READ", "1",
                        "session-1", "trace-1"))
                .assertNext(result -> {
                    assertEquals(1001L, result.userId());
                    assertEquals("EMP1001", result.username());
                    assertEquals("Super Admin", result.role());
                    assertEquals("1", result.bankIds().get(0));
                })
                .verifyComplete();

        ClientRequest request = captured.get();
        assertEquals("POST", request.method().name());
        assertEquals("/internal/auth/sessions/validate", request.url().getPath());
        assertEquals("sessionId=session-1&userId=1001", request.url().getQuery());
        assertEquals("1001", request.headers().getFirst(HeaderConstants.USER_ID));
        assertEquals("Super Admin", request.headers().getFirst(HeaderConstants.ROLES));
        assertEquals("1", request.headers().getFirst(HeaderConstants.BANK_IDS));
        assertEquals("api-gateway", request.headers().getFirst(HeaderConstants.CALLER_SERVICE));
        assertEquals("identity-service", request.headers().getFirst(HeaderConstants.INTERNAL_TARGET));
        assertFalse(request.headers().getFirst(HeaderConstants.INTERNAL_SIGNATURE).isBlank());
        assertEquals("trace-1", request.headers().getFirst(HeaderConstants.CORRELATION_ID));
    }

    @Test
    void retriesTransientFailureWithFreshInternalNonce() {
        AtomicInteger calls = new AtomicInteger();
        AtomicReference<String> firstNonce = new AtomicReference<>();
        AtomicReference<String> secondNonce = new AtomicReference<>();
        WebClient.Builder builder = WebClient.builder().exchangeFunction(request -> {
            if (calls.incrementAndGet() == 1) {
                firstNonce.set(request.headers().getFirst(HeaderConstants.INTERNAL_NONCE));
                return Mono.just(ClientResponse.create(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE)
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .body("{\"message\":\"temporary failure\"}")
                        .build());
            }
            secondNonce.set(request.headers().getFirst(HeaderConstants.INTERNAL_NONCE));
            return Mono.just(ClientResponse.create(org.springframework.http.HttpStatus.OK)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .body("""
                            {"success":true,"status":200,"data":{"valid":true,"userId":1001,
                            "username":"EMP1001","sessionId":"82b41ba8-0c1e-4e31-bd7f-4f4aa2dc9078",
                            "role":"Super Admin","permissions":["PROFILE_READ"],"bankIds":["1"]}}
                            """)
                    .build());
        });
        SessionVerificationClient client = new SessionVerificationClient(
                "http://identity-service",
                signer(),
                builder,
                CircuitBreaker.ofDefaults("test-session-retry"),
                3000);

        StepVerifier.create(client.verify(
                        "1001", "EMP1001", "Super Admin", "PROFILE_READ", "1",
                        "session-1", "trace-1"))
                .assertNext(result -> assertEquals(1001L, result.userId()))
                .verifyComplete();

        assertEquals(2, calls.get());
        assertFalse(firstNonce.get().isBlank());
        assertFalse(secondNonce.get().isBlank());
        org.junit.jupiter.api.Assertions.assertNotEquals(firstNonce.get(), secondNonce.get());
    }

    private TargetedInternalRequestSigner signer() {
        return new TargetedInternalRequestSigner(
                SECRET, SECRET, SECRET, SECRET, SECRET, SECRET, SECRET);
    }
}
