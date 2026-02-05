package com.lockreason.core.service;

import com.lockreason.core.domain.AnalysisRequest;
import com.lockreason.core.ports.in.AnaliseUseCase;
import com.lockreason.core.ports.out.AuditPort;
import com.lockreason.core.ports.out.ConfigurationPort;
import com.lockreason.core.ports.out.HumanQueuePort;
import com.lockreason.core.ports.out.RuleRepositoryPort;
import org.springframework.stereotype.Service;

@Service
public class AnaliseService implements AnaliseUseCase {

    private final RuleRepositoryPort ruleRepositoryPort;
    private final ConfigurationPort configurationPort;
    private final ConsensusEngineService consensusEngineService;
    private final HumanQueuePort humanQueuePort;
    private final AuditPort auditPort;

    public AnaliseService(RuleRepositoryPort ruleRepositoryPort, ConfigurationPort configurationPort, ConsensusEngineService consensusEngineService, HumanQueuePort humanQueuePort, AuditPort auditPort) {
        this.ruleRepositoryPort = ruleRepositoryPort;
        this.configurationPort = configurationPort;
        this.consensusEngineService = consensusEngineService;
        this.humanQueuePort = humanQueuePort;
        this.auditPort = auditPort;
    }

    @Override
    public void analisar(AnalysisRequest request) {
        // Implementation will be completed in subsequent tasks
    }
}
