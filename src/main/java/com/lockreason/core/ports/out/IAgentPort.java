package com.lockreason.core.ports.out;

import com.lockreason.core.domain.AgentResponse;
import com.lockreason.core.domain.AnalysisRequest;
import com.lockreason.core.domain.BusinessRule;

import java.util.List;

public interface IAgentPort {
    AgentResponse analyze(AnalysisRequest request, List<BusinessRule> applicableRules);
    String getAgentName();
}
