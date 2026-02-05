# Feature Specification: Data Contracts & Consensus Logic for AI-Lock-Engine

**Feature Branch**: `001-ai-consensus-logic`
**Created**: 2026-02-04
**Status**: Draft
**Input**: User description: "Data Contracts & Consensus Logic for AI-Lock-Engine specification..."

## Clarifications

### Session 2026-02-04
- Q: How should the system handle a scenario where two AI agents agree on the `status` but cite different `rule_id`s? → A: Treat as a divergence. The case is forwarded to the human review queue for analysis.
- Q: Should the retry mechanism differentiate between transient (e.g., temporary network failure) and permanent (e.g., authentication failure) errors? → A: Yes, only retry on transient errors (like timeouts or 5xx server errors). Forward permanent errors (like 4xx client errors) directly to the human queue.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Automated Consensus Analysis (Priority: P1)

As a system, I need to receive a raw text reason for a transaction lock, analyze it against a dynamic set of business rules using multiple AI agents, and reach a consensus to automate the final classification (Approve, Block, or Doubt).

**Why this priority**: This is the core value proposition of the engine, enabling automated, high-confidence decision-making.

**Independent Test**: A request with a specific lock reason can be sent to the system's input endpoint. The system should process it, and the final, correct classification should be sent to the appropriate outbound channel without any human intervention.

**Acceptance Scenarios**:

1.  **Given** two active AI agents receive a lock reason that clearly matches "Rule-A", **When** both agents agree on the status `BLOQUEADO` and `rule_id` "Rule-A", **Then** the system automatically sends the `BLOQUEADO` response to the originating platform.
2.  **Given** two active AI agents receive a lock reason, **When** one agent returns `BLOQUEADO` and the other returns `APROVADO`, **Then** the system forwards the case to the human review queue.
3.  **Given** an active AI agent receives a lock reason with no clear matching rule, **When** the agent returns a status of `DUVIDA`, **Then** the system forwards the case to the human review queue.

---

### User Story 2 - Runtime System Configuration (Priority: P2)

As an administrator, I need to configure the system's behavior in real-time without requiring a redeployment. This includes swapping active AI agents (e.g., enabling/disabling Gemini or Copilot) and tuning parameters like cache TTLs and model temperature.

**Why this priority**: Enables operational flexibility, A/B testing of AI models, and rapid response to provider issues or cost changes.

**Independent Test**: The administrator can update a configuration item in the `System_Config` DynamoDB table. Within the defined TTL, new incoming requests should be processed using the updated configuration (e.g., by a different set of AI agents).

**Acceptance Scenarios**:

1.  **Given** the `ACTIVE_AGENTS` config is `['GEMINI', 'COPILOT']`, **When** an administrator changes it to `['GEMINI']`, **Then** subsequent analyses are performed only by the Gemini agent within 2 minutes.
2.  **Given** the `CACHE_TTL` is "120s", **When** an administrator changes it to "60s", **Then** the system refreshes its configuration from the database at the new, shorter interval.

---

### User Story 3 - Audit Trail for AI Decisions (Priority: P3)

As an auditor or analyst, I need a clear audit trail for every decision made. In cases of AI agent disagreement or system failure, I must be able to review the detailed reasoning from each agent to understand the discrepancy and improve the rules over time.

**Why this priority**: Ensures transparency, accountability, and provides the necessary data for continuous improvement of the AI prompts and business rules.

**Independent Test**: After a divergent consensus occurs, the auditor can query an audit log (e.g., in DynamoDB) using the request's `correlation_id` and find a record containing the complete, unaltered `reasoning` text from both agents involved.

**Acceptance Scenarios**:

1.  **Given** Agent A and Agent B disagree on an analysis, **When** the case is forwarded to the human queue, **Then** a log entry is created in the audit database containing the `correlation_id`, timestamp, and the full `reasoning` from both Agent A and Agent B.
2.  **Given** an agent call times out, **When** the system fails over to the human queue, **Then** an error event is logged in the audit database with the `correlation_id` and the nature of the error.

---

### Edge Cases

-   **AI Agent Timeout/Error**: What happens if one or more AI agent APIs are slow, unresponsive, or return an error? The system will retry once only on transient errors (e.g., timeouts, 5xx HTTP status codes). Permanent errors (e.g., 4xx HTTP status codes) will result in an immediate escalation to the human queue without a retry.
-   **Malformed Agent Response**: How does the system handle a response from an AI agent that doesn't conform to the strict JSON output schema? The response should be treated as an error and trigger the fallback mechanism.
-   **Configuration Not Found**: What happens if the `System_Config` table or a required key is missing from DynamoDB? The system should fail safe, potentially by halting processing or using a secure default (e.g., send all cases to human review).

## Requirements *(mandatory)*

### Functional Requirements

-   **FR-001**: System MUST accept a unified input schema (`correlation_id`, `raw_text`, `platform`, `customer_id`, `timestamp`).
-   **FR-002**: System MUST dynamically fetch and inject active business rules from a DynamoDB source into the AI prompt.
-   **FR-003**: All outbound AI agent adapters MUST conform to the specified `ai_agent_output_schema` (`status`, `rule_id`, `confidence`, `reasoning`).
-   **FR-004**: The consensus engine MUST automatically finalize a decision if all active agents return an identical `status` and `rule_id`.
-   **FR-005**: The consensus engine MUST escalate to a human review queue if agents provide conflicting responses (`status` or `rule_id` mismatch), if any agent returns a `DUVIDA` status, or if a system error occurs.
-   **FR-006**: System MUST support real-time configuration of active agents and system parameters via a `System_Config` table in DynamoDB.
-   **FR-007**: System MUST use a Zero-Shot-In-Context prompting strategy with a predefined base template.
-   **FR-008**: System MUST publish distinct events for successful analysis, required manual analysis, and processing failures.
-   **FR-009**: On agent divergence, the complete `reasoning` text from all involved agents MUST be logged to an audit data store.

### Key Entities *(include if feature involves data)*

-   **AnalysisRequest**: Represents the inbound request, conforming to the `input_schema`.
-   **BusinessRule**: Represents a single rule definition, conforming to the `business_rules_schema`.
-   **AgentResponse**: Represents the structured output from an AI agent adapter, conforming to the `ai_agent_output_schema`.
-   **SystemConfiguration**: Represents the runtime feature toggles and parameters stored in DynamoDB.
-   **AuditLog**: Represents the record of a decision, especially for divergent or failed analyses, containing the reasoning of all agents.

## Success Criteria *(mandatory)*

### Measurable Outcomes

-   **SC-001**: At least 90% of incoming requests that have a clearly applicable business rule are processed and classified automatically without human intervention.
-   **SC-002**: A change in the `ACTIVE_AGENTS` runtime configuration is live and affecting new requests within 2 minutes of the change being made in the database.
-   **SC-003**: The system can successfully process an average of 100 analysis requests per minute during peak load.
-   **SC-004**: In 100% of cases where AI agents disagree, the full, unaltered reasoning from all agents is successfully persisted in the audit log.