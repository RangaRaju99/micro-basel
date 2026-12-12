package com.baseltrack.dto.response;
import java.time.Instant;
public record ForgotPasswordResponse(Long resetRequestId,Instant expiryTime) {}
