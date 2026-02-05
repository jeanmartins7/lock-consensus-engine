package com.lockreason.core.service;

import com.lockreason.core.domain.AgentResponse;
import com.lockreason.core.domain.AnalysisRequest;
import com.lockreason.core.domain.BusinessRule;
import com.lockreason.core.ports.out.IAgentPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class ConsensusEngineServiceTest {

    private IAgentPort geminiAgent;
    private IAgentPort copilotAgent;
    private ConsensusEngineService consensusEngineService;

    @BeforeEach
    void setUp() {
        geminiAgent = Mockito.mock(IAgentPort.class);
        when(geminiAgent.getAgentName()).thenReturn("Gemini");

        copilotAgent = Mockito.mock(IAgentPort.class);
        when(copilotAgent.getAgentName()).thenReturn("Copilot");

        List<IAgentPort> agents = List.of(geminiAgent, copilotAgent);
        consensusEngineService = new ConsensusEngineService(agents);
    }

    private final AnalysisRequest testRequest = new AnalysisRequest(UUID.randomUUID(), "test", AnalysisRequest.Platform.UNKNOWN, "cust1", Instant.now());
    private final List<BusinessRule> testRules = List.of(new BusinessRule("R1", "Rule 1", 1, true, "v1"));

    @Test
    void whenAgentsAgree_thenReturnsConsensus() throws ExecutionException, InterruptedException {
        AgentResponse geminiResponse = new AgentResponse(AgentResponse.Status.BLOQUEADO, "R1", 0.9, "Gemini says block");
        AgentResponse copilotResponse = new AgentResponse(AgentResponse.Status.BLOQUEADO, "R1", 0.85, "Copilot says block");

        when(geminiAgent.analyze(any(), any())).thenReturn(geminiResponse);
        when(copilotAgent.analyze(any(), any())).thenReturn(copilotResponse);

        var result = consensusEngineService.reachConsensus(testRequest, testRules);

        assertTrue(result.isPresent());
        assertEquals(AgentResponse.Status.BLOQUEADO, result.get().status());
        assertEquals("R1", result.get().ruleId());
    }

    @Test
    void whenAgentsDisagreeOnStatus_thenReturnsEmpty() throws ExecutionException, InterruptedException {
        AgentResponse geminiResponse = new AgentResponse(AgentResponse.Status.BLOQUEADO, "R1", 0.9, "Gemini says block");
        AgentResponse copilotResponse = new AgentResponse(AgentResponse.Status.APROVADO, "R1", 0.85, "Copilot says approve");

        when(geminiAgent.analyze(any(), any())).thenReturn(geminiResponse);
        when(copilotAgent.analyze(any(), any())).thenReturn(copilotResponse);

        var result = consensusEngineService.reachConsensus(testRequest, testRules);

        assertFalse(result.isPresent());
    }

    @Test
    void whenAgentsDisagreeOnRuleId_thenReturnsEmpty() throws ExecutionException, InterruptedException {
        AgentResponse geminiResponse = new AgentResponse(AgentResponse.Status.BLOQUEADO, "R1", 0.9, "Gemini says block on R1");
        AgentResponse copilotResponse = new AgentResponse(AgentResponse.Status.BLOQUEADO, "R2", 0.85, "Copilot says block on R2");

        when(geminiAgent.analyze(any(), any())).thenReturn(geminiResponse);
        when(copilotAgent.analyze(any(), any())).thenReturn(copilotResponse);

        var result = consensusEngineService.reachConsensus(testRequest, testRules);
        
        assertFalse(result.isPresent());
    }
    
    @Test
    void whenOneAgentIsDoubtful_thenReturnsEmpty() throws ExecutionException, InterruptedException {
        AgentResponse geminiResponse = new AgentResponse(AgentResponse.Status.DUVIDA, null, 0.5, "Gemini is unsure");
        AgentResponse copilotResponse = new AgentResponse(AgentResponse.Status.BLOQUEADO, "R1", 0.9, "Copilot says block");

        when(geminiAgent.analyze(any(), any())).thenReturn(geminiResponse);
        when(copilotAgent.analyze(any(), any())).thenReturn(copilotResponse);
        
        var result = consensusEngineService.reachConsensus(testRequest, testRules);

        assertFalse(result.isPresent());
    }

    @Test
    void whenAgentThrowsException_thenItIsPropagated() {
        when(geminiAgent.analyze(any(), any())).thenThrow(new RuntimeException("API Error"));
        AgentResponse copilotResponse = new AgentResponse(AgentResponse.Status.BLOQUEADO, "R1", 0.9, "Copilot is fine");
        when(copilotAgent.analyze(any(), any())).thenReturn(copilotResponse);

        assertThrows(ExecutionException.class, () -> {
            consensusEngineService.reachConsensus(testRequest, testRules);
        });
    }
}
