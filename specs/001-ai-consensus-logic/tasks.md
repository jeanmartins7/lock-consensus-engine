# Tasks: Data Contracts & Consensus Logic for AI-Lock-Engine

**Input**: Design documents from `specs/001-ai-consensus-logic/`
**Prerequisites**: plan.md, spec.md, data-model.md, contracts/

---

## Phase 1: Setup

**Purpose**: Initialize the project structure and dependencies.

- [x] T001 Initialize a new Maven project with Java 21 and Spring Boot 3.x in `pom.xml`
- [x] T002 Create the base package structure (`com.lockreason.core`, `com.lockreason.adapter`) as defined in `plan.md`
- [x] T003 [P] Configure basic logging (Logback) in `src/main/resources/logback-spring.xml`
- [x] T004 [P] Set up Docker Compose file for local DynamoDB and LocalStack (SQS) in `docker-compose.yml`

---

## Phase 2: Foundational (Hexagonal Core)

**Purpose**: Build the core domain logic and port interfaces, ensuring complete isolation from infrastructure.

- [x] T005 [P] Implement all domain entities (`AnalysisRequest`, `BusinessRule`, `AgentResponse`, etc.) as Java Records in `src/main/java/com/lockreason/core/domain/`
- [x] T006 [P] Define the inbound port interface `AnaliseUseCase` in `src/main/java/com/lockreason/core/ports/in/`
- [x] T007 [P] Define outbound port interface `IAgentPort` for AI agents in `src/main/java/com/lockreason/core/ports/out/`
- [x] T008 [P] Define outbound port interface `RuleRepositoryPort` for business rules in `src/main/java/com/lockreason/core/ports/out/`
- [x] T009 [P] Define outbound port interface `ConfigurationPort` for runtime config in `src/main/java/com/lockreason/core/ports/out/`
- [x] T010 [P] Define outbound port interface `HumanQueuePort` for escalations in `src/main/java/com/lockreason/core/ports/out/`
- [x] T011 [P] Define outbound port interface `AuditPort` for logging results in `src/main/java/com/lockreason/core/ports/out/`

**Checkpoint**: Core domain is fully defined and isolated. It should compile without any infrastructure dependencies (like AWS SDK or Spring).

---

## Phase 3: User Story 1 - Automated Consensus Analysis (🎯 MVP)

**Goal**: Implement the core logic for receiving a request, orchestrating AI agents (mocks), and reaching a consensus.

**Independent Test**: An HTTP request to the `/v1/analyze` endpoint triggers the full consensus flow using mock agents, and the result is logged.

### Tests for User Story 1

- [x] T012 [P] [US1] Write unit tests for `ConsensusEngineService` covering agreement, disagreement, and error scenarios in `src/test/java/com/lockreason/core/service/ConsensusEngineServiceTest.java`

### Implementation for User Story 1

- [x] T013 [P] [US1] Create `MockGeminiAgentAdapter` and `MockCopilotAgentAdapter` that implement `IAgentPort` and return static responses in `src/main/java/com/lockreason/adapter/out/ai/`
- [x] T014 [US1] Implement the `PromptFactory` service to securely construct prompts from templates and inputs in `src/main/java/com/lockreason/core/service/PromptFactory.java`
- [x] T015 [US1] Implement `ConsensusEngineService` using `StructuredTaskScope` to call `IAgentPort` implementations in parallel in `src/main/java/com/lockreason/core/service/ConsensusEngineService.java`
- [ ] T016 [US1] Implement the `AnaliseUseCase` core logic which orchestrates the calls to repositories and the consensus engine in `src/main/java/com/lockreason/core/service/AnaliseService.java`
- [ ] T017 [US1] Implement the inbound `AnalysisController` for the REST webhook (`/v1/analyze`) in `src/main/java/com/lockreason/adapter/in/web/AnalysisController.java`

**Checkpoint**: The system can accept a request, run the consensus logic with mocks, and determine a final outcome. This is the functional MVP.

---

## Phase 4: User Story 2 - Runtime System Configuration

**Goal**: Implement the persistence adapters for DynamoDB to manage business rules and runtime configuration dynamically.

### Tests for User Story 2

- [ ] T018 [P] [US2] Write integration tests for the DynamoDB adapters using Testcontainers in `src/test/java/com/lockreason/adapter/out/persistence/`

### Implementation for User Story 2

- [ ] T019 [P] [US2] Implement `RuleRepositoryAdapter` to fetch rules from DynamoDB, fulfilling `RuleRepositoryPort`, in `src/main/java/com/lockreason/adapter/out/persistence/RuleRepositoryAdapter.java`
- [ ] T020 [P] [US2] Implement `ConfigurationAdapter` to fetch system settings from DynamoDB, fulfilling `ConfigurationPort`, in `src/main/java/com/lockreason/adapter/out/persistence/ConfigurationAdapter.java`
- [ ] T021 [US2] Integrate a Caffeine cache into the `ConfigurationAdapter` to meet the 2-minute refresh requirement.

**Checkpoint**: The system can now fetch its configuration and business rules directly from a live DynamoDB table.

---

## Phase 5: User Story 3 - Audit Trail for AI Decisions

**Goal**: Implement the logic to log all decisions and forward divergent cases to a human review queue.

### Implementation for User Story 3

- [ ] T022 [P] [US3] Implement `SqsHumanQueueAdapter` to send messages to an SQS queue, fulfilling `HumanQueuePort`, in `src/main/java/com/lockreason/adapter/out/queue/SqsHumanQueueAdapter.java`
- [ ] T023 [P] [US3] Implement `DynamoDbAuditAdapter` to persist the `AuditLog` entity, fulfilling `AuditPort`, in `src/main/java/com/lockreason/adapter/out/persistence/DynamoDbAuditAdapter.java`
- [ ] T024 [US3] Integrate the `AuditPort` and `HumanQueuePort` calls into the `AnaliseService` to be triggered on consensus success, failure, or divergence.
- [ ] T028 [P] [US3] Define domain event records (`AnaliseConcluidaEvent`, `AnaliseManualRequiredEvent`) in `src/main/java/com/lockreason/core/domain/events/`
- [ ] T029 [P] [US3] Define an `EventPublisherPort` interface in `src/main/java/com/lockreason/core/ports/out/`
- [ ] T030 [P] [US3] Implement a `SpringEventPublisherAdapter` using Spring's `ApplicationEventPublisher` in `src/main/java/com/lockreason/adapter/out/events/`
- [ ] T031 [US3] Integrate the `EventPublisherPort` into the `AnaliseService` to publish the appropriate events after a final decision is made.

**Checkpoint**: All final decisions are audited, and escalations are correctly routed to the SQS queue.

---

## Phase 6: AI Intelligence Layer (Connecting to Real Agents)

**Purpose**: Replace the mock AI adapters with real implementations.

- [ ] T025 [P] Implement `GeminiAgentAdapter` using Java's `HttpClient` to call the Gemini API in `src/main/java/com/lockreason/adapter/out/ai/GeminiAgentAdapter.java`
- [ ] T026 [P] Implement `CopilotAgentAdapter` to call the Azure OpenAI API in `src/main/java/com/lockreason/adapter/out/ai/CopilotAgentAdapter.java`
- [ ] T027 [P] Add configuration properties to `application.yml` for AI API keys, endpoints, and model names.

---

## Dependencies & Execution Order

-   **Phase 1 (Setup)** & **Phase 2 (Foundational)** must be completed first. They are the bedrock for all other work.
-   Once Phase 2 is done, User Stories can be developed.
-   **User Story 1 (Phase 3)** is the highest priority and the core MVP. It depends only on Phase 2.
-   **User Story 2 (Phase 4)** can be worked on in parallel with US1, as it deals with persistence adapters for the ports defined in Phase 2.
-   **User Story 3 (Phase 5)** depends on the completion of US1, as it handles the *outcomes* of the consensus process.
-   **Phase 6** can begin after Phase 3 is complete, as it replaces the mocks created in that phase.

---

## Implementation Strategy

### MVP First (User Story 1)

1.  Complete **Phase 1: Setup** and **Phase 2: Foundational**.
2.  Complete **Phase 3: User Story 1**.
3.  **STOP and VALIDATE**: At this point, you have a fully functional, testable core application that works with predictable mock agents. This is the ideal state for an initial end-to-end demo.

### Incremental Delivery

1.  Deliver the MVP.
2.  Add **Phase 4 (US2)** to enable dynamic rule and config management.
3.  Add **Phase 5 (US3)** to enable auditing and human escalation.
4.  Finally, complete **Phase 6** to swap in the real AI agents, making the system fully operational.
