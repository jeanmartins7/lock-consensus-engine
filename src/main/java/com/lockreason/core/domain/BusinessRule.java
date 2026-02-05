package com.lockreason.core.domain;

public record BusinessRule(
    String ruleId,
    String description,
    int priority,
    boolean active,
    String version
) {}
