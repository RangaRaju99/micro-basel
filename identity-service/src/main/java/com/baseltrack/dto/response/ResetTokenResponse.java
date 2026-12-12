package com.baseltrack.dto.response;
import java.time.Instant;
public record ResetTokenResponse(boolean tokenValid,Instant expiryTime) {}
