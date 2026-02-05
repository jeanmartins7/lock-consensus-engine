package com.lockreason.core.ports.out;

import com.lockreason.core.domain.BusinessRule;

import java.util.List;

public interface RuleRepositoryPort {
    List<BusinessRule> findActiveRules();
}
