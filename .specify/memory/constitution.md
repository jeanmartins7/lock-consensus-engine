<!--
Sync Impact Report:
- Version change: 0.0.0 → 1.0.0
- List of modified principles:
  - [PRINCIPLE_1_NAME] → Vendor Agnostic
  - [PRINCIPLE_2_NAME] → Determinismo de Fluxo
  - [PRINCIPLE_3_NAME] → Runtime Configuration
  - [PRINCIPLE_4_NAME] → Hexagonal Architecture
  - [PRINCIPLE_5_NAME] → Prompt Engineering & Output Contracts
- Added sections:
  - Mission
  - Domain Core Definition
  - Integration Contracts
  - Architecture Constraints
- Removed sections: None
- Templates requiring updates:
  - ✅ .specify/templates/plan-template.md
  - ✅ .specify/templates/spec-template.md
  - ✅ .specify/templates/tasks-template.md
- Follow-up TODOs: None
-->

# AI-Lock-Consensus-Engine Constitution

## Mission

**System Identity**: LockReasonAI
**Mission**: Automatizar a classificação de bloqueios de compra através do consenso entre LLMs.

## Core Principles

### I. Vendor Agnostic
O núcleo da aplicação não deve ter conhecimento direto de fornecedores específicos de IA (ex: Gemini, Copilot) ou de serviços de mensageria. A interação com esses serviços deve ser feita através de abstrações (Ports & Adapters) para garantir a flexibilidade e a troca de implementações sem impacto no core.

### II. Determinismo de Fluxo
Em cenários de divergência de análise entre os agentes de IA, ou quando a confiança em uma resposta automática é baixa, o sistema deve priorizar a intervenção humana. O fluxo deve ser desenhado para escalar para um analista humano como o "mestre" da decisão, garantindo segurança e precisão.

### III. Runtime Configuration
O sistema deve permitir a troca de componentes e a alteração de lógicas de negócio em tempo de execução, sem a necessidade de um novo deploy. Isso inclui a habilitação/desabilitação de agentes de IA e a estratégia de consenso (unanimidade vs. maioria). As configurações serão gerenciadas via DynamoDB com um cache local (Caffeine) para performance.

### IV. Hexagonal Architecture
A arquitetura do sistema seguirá o padrão Hexagonal (Ports & Adapters). A lógica de negócio (core) deve ser isolada e exposta através de portas (inbound/outbound), com as implementações de tecnologia (frameworks, bancos de dados, APIs externas) residindo nos adaptadores.

### V. Prompt Engineering & Output Contracts
A engenharia de prompts deve ser versionada e garantir a injeção dinâmica de regras de negócio. O formato de saída dos LLMs deve ser estritamente JSON. É proibida a "alucinação"; se um agente não puder tomar uma decisão baseada nas regras fornecidas, ele deve retornar um estado que indique a necessidade de revisão humana.

### VI. Observability
Para fins de auditoria, depuração e melhoria contínua, todos os logs relacionados a uma análise devem conter o "reasoning" (raciocínio) detalhado de cada agente de IA envolvido no processo de decisão.

## Domain Core Definition

- **Entities**:
  - `Analise`: Contexto completo da requisição de bloqueio.
  - `RegraNegocio`: Snapshot da regra vinda do DynamoDB no momento da análise.
  - `Consenso`: Resultado da comparação entre os agentes ativos.
- **Inbound Ports**:
  - `AnalisePort`: Recebe o motivo do bloqueio e inicia o processo.
  - `ConfigTogglePort`: Gerencia quais agentes de IA estão ativos.
- **Outbound Ports**:
  - `IAgentProvider`: Contrato para integração com LLMs (`analyze(input, rules)`).
  - `RuleRepository`: Porta para persistência de regras (DynamoDB).
  - `NotificationPort`: Porta para resposta ao cliente (Teams/Slack/Pipefy).
  - `HumanQueuePort`: Porta para fallback manual.

## Architecture Constraints

- **Threading Model**: O sistema utilizará Java 21 Virtual Threads (Project Loom) para otimizar operações de I/O intensivas, como as chamadas para os LLMs.
- **Event Strategy**: A comunicação de eventos internos será assíncrona, utilizando mecanismos como o `ApplicationEventPublisher` do Spring ou similar.

## Integration Contracts

- **Inbound**:
  - `REST_WEBHOOK`: Endpoint genérico `/v1/analyze` para recepção de eventos.
- **Outbound**:
  - `DYNAMO_SCHEMA`:
    - **PK**: `RULE#ID`
    - **SK**: `VERSION#TIMESTAMP`

## Governance

As regras aqui definidas substituem quaisquer outras práticas ou convenções. Todas as novas funcionalidades e alterações devem estar em conformidade com esta constituição. As emendas requerem documentação, aprovação e um plano de migração, se necessário.

**Version**: 1.0.0 | **Ratified**: 2026-02-04 | **Last Amended**: 2026-02-04