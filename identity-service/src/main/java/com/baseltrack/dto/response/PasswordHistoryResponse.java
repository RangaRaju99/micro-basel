package com.baseltrack.dto.response;
import java.time.Instant;
public record PasswordHistoryResponse(Long historyId,Instant changedAt) {}
