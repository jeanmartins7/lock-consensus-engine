package com.lockreason.core.domain;

import java.time.Instant;
import java.util.UUID;

public record AnalysisRequest(
    UUID correlationId,
    String rawText,
    Platform platform,
    String customerId,
    Instant timestamp
) {
    public enum Platform {
        TEAMS, SLACK, PIPEFY, UNKNOWN
    }
}
