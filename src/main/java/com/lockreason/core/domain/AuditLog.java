package com.lockreason.core.domain;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AuditLog(
    UUID correlationId,
    Instant timestamp,
    FinalStatus finalStatus,
    List<AgentResponse> agentResponses,
    String notes
) {
    public enum FinalStatus {
        APROVADO, BLOQUEADO, REVISAO_HUMANA
    }
}
