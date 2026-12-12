package com.baseltrack.dto.request;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
public record LogoutRequest(@NotNull(message="Session ID is required") UUID sessionId) {}
