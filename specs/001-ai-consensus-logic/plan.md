# Implementation Plan: Data Contracts & Consensus Logic for AI-Lock-Engine

**Branch**: `001-ai-consensus-logic` | **Date**: 2026-02-04 | **Spec**: [./spec.md](./spec.md)
**Input**: Feature specification from `specs/001-ai-consensus-logic/spec.md`

## Summary

This plan outlines the implementation of the `LockReasonAI` consensus engine. The core objective is to create a Hexagonal, event-driven system in Java 21 that orchestrates multiple AI agents (Gemini, Copilot) to classify transaction lock reasons. Key features include runtime configuration of agents via DynamoDB, a robust consensus algorithm that defaults to human review in case of disagreement, and a clear audit trail for all AI-driven decisions. The system is designed for high I/O throughput using Virtual Threads.

## Technical Context

**Language/Version**: Java 21
**Primary Dependencies**: Spring Boot 3.x, AWS SDK v2 (DynamoDB, SQS), Project Loom (Virtual Threads), Caffeine Cache, JUnit 5, Mockito
**Storage**: AWS DynamoDB
**Testing**: JUnit 5, Mockito, Testcontainers (for local DynamoDB testing)
**Target Platform**: AWS Cloud Environment (e.g., ECS, EKS)
**Project Type**: Backend Service (Hexagonal/Ports & Adapters Architecture)
**Performance Goals**: Process 100 analysis requests/minute; AI consensus sub-10 seconds.
**Constraints**: The core domain logic MUST NOT have direct dependencies on any external framework or SDK (e.g., AWS, Gemini). AI model temperature MUST be 0.0 for deterministic outputs.
**Scale/Scope**: Designed to handle thousands of daily transactions with a configurable set of AI agents.

## Constitution Check

*GATE: The implementation must adhere to the principles defined in the project constitution.*

-   **Vendor Agnostic**: Core logic must interact with AI providers and messaging systems via abstract ports.
-   **Determinismo de Fluxo**: In case of ambiguity or disagreement, the system must escalate to a human.
-   **Runtime Configuration**: Agent selection and operational parameters must be configurable without redeployment.
-   **Hexagonal Architecture**: A strict separation between the core domain and infrastructure adapters must be maintained.
-   **Prompt Engineering & Output Contracts**: AI interactions must use versioned, secure prompts and expect strict JSON outputs.
-   **Observability**: Detailed reasoning from all AI agents must be logged for auditing.

## Project Structure

### Documentation (this feature)

```text
specs/001-ai-consensus-logic/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
├── contracts/           # Phase 1 output
│   ├── openapi.yaml
│   └── sqs_message.json
└── tasks.md             # Phase 2 output
```

### Source Code (repository root)

The project will follow a standard Maven project structure, organized by architectural layers (Hexagonal).

```text
src/
└── main/
    └── java/
        └── com/
            └── lockreason/
                ├── Application.java
                ├── core/
                │   ├── domain/         # Entities (Analise, RegraNegocio, etc.)
                │   ├── ports/
                │   │   ├── in/         # Use Case Interfaces (e.g., AnaliseUseCase)
                │   │   └── out/        # Repository/Provider Interfaces (e.g., IAgentPort)
                │   └── service/        # Core business logic implementation
                └── adapter/
                    ├── in/
                    │   └── web/        # REST Controllers for webhooks
                    └── out/
                        ├── ai/         # AI Agent implementations (Gemini, Copilot)
                        ├── persistence/# DynamoDB repositories
                        └── queue/      # SQS message producers

src/
└── test/
    └── java/
        └── com/
            └── lockreason/
                # Unit and Integration tests mirroring the main structure
```

**Structure Decision**: A single project with a modular structure based on Hexagonal Architecture is chosen. This aligns perfectly with the "Vendor Agnostic" constitutional principle, ensuring the core logic remains isolated from infrastructure concerns.

## Complexity Tracking

> No constitutional violations detected. All design decisions align with the established principles.