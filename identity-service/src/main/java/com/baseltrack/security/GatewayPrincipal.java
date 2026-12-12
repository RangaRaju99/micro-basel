package com.baseltrack.security;

import java.io.Serializable;
import java.util.List;

public record GatewayPrincipal(
        String userId,
        String username,
        List<String> roles,
        List<String> permissions,
        List<String> bankIds,
        String sessionId) implements Serializable {
}
