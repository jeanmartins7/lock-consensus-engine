# LockReasonAI 🛡️🤖


`ockReasonAI` é um motor de orquestração inteligente projetado para automatizar a classificação de bloqueios de compras em e-commerce. O sistema utiliza um modelo de Multi-Agent Consensus (Gemini + GitHub Copilot) para validar regras de negócio dinâmicas e reduzir drasticamente a análise manual de transações.

## 🏗️ Arquitetura

O projeto segue os princípios da `Arquitetura Hexagonal (Ports & Adapters)` e `EDA (Event-Driven Architecture)`, garantindo que o núcleo de decisão seja isolado de fornecedores externos.

- `Core`: Lógica de consenso e gerenciamento de regras.

- `Adapters Inbound`: MS Teams, Pipefy, Slack e REST.

- `Adapters Outbound`: DynamoDB (Regras), Gemini/Copilot (LLMs), SQS (Fila Humana).

- `Concurrency`: Implementado com Java 21 Virtual Threads e StructuredTaskScope.

## 🚀 Tecnologias

- `Linguagem`: Java 21 (Loom & Structured Concurrency)

- `IA`: Google Gemini 1.5 Pro & GitHub Copilot (Azure OpenAI)

- `Banco de Dados`: Amazon DynamoDB (NoSQL)

- `Mensageria`: Amazon SNS/SQS (Event-Driven)

- `Documentação`: Speckit (Constitution, Specification, Clarify, Plan)

- `OS/Dev`: Arch Linux / Docker LocalStack

## ⚙️ Funcionalidades Principais

1. Consenso Multi-Agente: As IAs devem concordar na regra e no status para aprovação automática.

2. Runtime Hot-Swap: Troque de provedor de IA (ex: mudar de Copilot para Llama 3) via Feature Toggle no DynamoDB sem reiniciar a aplicação.

3. Prompt Engineering Dinâmico: As regras de bloqueio são injetadas no contexto dos agentes em tempo real a partir de um catálogo versionado.

4. Fila Humanizada: Em caso de divergência entre os agentes ou baixa confiança, o caso é escalado automaticamente para revisão manual.

## 📂 Estrutura do Projeto

```Plaintext
├── src/main/java/com/lockreason/ai
│   ├── application/        # Use Cases e Ports
│   ├── domain/             # Entidades e Lógica de Consenso (Puro)
│   ├── adapters/
│   │   ├── inbound/        # MS Teams, Webhooks Pipefy
│   │   └── outbound/       # DynamoDB, Gemini, Copilot, SQS
├── docs/speckit/           # Documentação Técnica Viva
└── terraform/              # Infraestrutura como Código
```

## 🛠️ Configuração de Desenvolvimento

### Pré-requisitos

- JDK 21

- Docker (para DynamoDB Local e LocalStack)

- Configurações de API Key no .env (Gemini & Azure)

### Execução

1. Suba os containers de infraestrutura local:

```bash
docker-compose up
```

2. Execute a aplicação:

```bash
./mvnw spring-boot:run
```


## 📜 Governança Técnica (Speckit)

Este projeto é regido pelos contratos definidos na pasta `/docs/speckit`:

`constitution`: Princípios arquiteturais.

`specification`: Contratos de dados e schemas.

`checklist`: Critérios de aceite para PRs.

`plan`: Roadmap de implementação.