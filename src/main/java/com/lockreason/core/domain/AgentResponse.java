package com.lockreason.core.domain;

public record AgentResponse(
    Status status,
    String ruleId,
    double confidence,
    String reasoning
) {
    public enum Status {
        APROVADO, BLOQUEADO, DUVIDA
    }
}
