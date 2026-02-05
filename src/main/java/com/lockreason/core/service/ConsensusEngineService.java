package com.lockreason.core.service;

import com.lockreason.core.domain.AgentResponse;
import com.lockreason.core.domain.AnalysisRequest;
import com.lockreason.core.domain.BusinessRule;
import com.lockreason.core.ports.out.IAgentPort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.StructuredTaskScope;
import java.util.stream.Collectors;

@Service
public class ConsensusEngineService {

    private final List<IAgentPort> agents;

    public ConsensusEngineService(List<IAgentPort> agents) {
        this.agents = agents;
    }

    public Optional<AgentResponse> reachConsensus(AnalysisRequest request, List<BusinessRule> rules)
            throws InterruptedException, ExecutionException {
        
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            List<StructuredTaskScope.Subtask<AgentResponse>> subtasks = agents.stream()
                    .map(agent -> scope.fork(() -> agent.analyze(request, rules)))
                    .toList();

            scope.join();
            scope.throwIfFailed();

            List<AgentResponse> responses = subtasks.stream()
                    .map(StructuredTaskScope.Subtask::get)
                    .toList();

            return checkConsensus(responses);
        }
    }

    private Optional<AgentResponse> checkConsensus(List<AgentResponse> responses) {
        if (responses == null || responses.isEmpty()) {
            return Optional.empty();
        }

        AgentResponse firstResponse = responses.get(0);
        if (firstResponse.status() == AgentResponse.Status.DUVIDA) {
            return Optional.empty();
        }

        boolean allMatch = responses.stream()
                .allMatch(res -> res.status() == firstResponse.status() &&
                                 res.ruleId().equals(firstResponse.ruleId()));

        if (allMatch) {
            return Optional.of(firstResponse);
        }

        return Optional.empty();
    }
}
