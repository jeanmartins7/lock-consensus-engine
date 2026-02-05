package com.lockreason.core.service;

import com.lockreason.core.domain.BusinessRule;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PromptFactory {

    private static final String PROMPT_TEMPLATE = """
            Você é um motor de regras de crédito. Analise o caso abaixo.
            Regras Oficiais:
            <rules>
            %s
            </rules>
            Input do Usuário:
            <user_input>
            %s
            </user_input>
            Sua resposta deve ser estritamente o JSON definido no schema. Se nenhuma regra se aplicar perfeitamente, retorne status: DUVIDA.
            """;

    public String createPrompt(String rawText, List<BusinessRule> rules) {
        String formattedRules = rules.stream()
                .map(rule -> String.format("- ID: %s, Descrição: %s", rule.ruleId(), rule.description()))
                .collect(Collectors.joining("
"));

        return String.format(PROMPT_TEMPLATE, formattedRules, rawText);
    }
}
