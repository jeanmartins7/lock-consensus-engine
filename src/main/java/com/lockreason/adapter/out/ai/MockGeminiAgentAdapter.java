package com.lockreason.adapter.out.ai;

import com.lockreason.core.domain.AgentResponse;
import com.lockreason.core.domain.AnalysisRequest;
import com.lockreason.core.domain.BusinessRule;
import com.lockreason.core.ports.out.IAgentPort;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile("local")
public class MockGeminiAgentAdapter implements IAgentPort {

    @Override
    public AgentResponse analyze(AnalysisRequest request, List<BusinessRule> applicableRules) {
        // Simulate a consistent response for testing
        if (request.rawText().contains("crédito")) {
            return new AgentResponse(AgentResponse.Status.BLOQUEADO, "R-LIMIT-01", 0.95, "Mock Gemini: Blocked due to credit limit.");
        }
        return new AgentResponse(AgentResponse.Status.APROVADO, "R-GEN-01", 0.99, "Mock Gemini: Approved.");
    }

    @Override
    public String getAgentName() {
        return "MockGemini";
    }
}
