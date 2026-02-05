# Data Model: AI Consensus Engine

**Objective**: To define the core data structures (Entities) used within the LockReasonAI system, as identified in the feature specification.

---

### 1. AnalysisRequest

Represents the complete, unified inbound request for analysis after being normalized by an inbound adapter (e.g., from a Webhook).

-   **Source**: `spec.md § Key Entities`
-   **Attributes**:
    -   `correlationId` (UUID, Primary Identifier): A unique ID for tracking the request through its entire lifecycle.
    -   `rawText` (String): The original, unaltered text reason for the lock provided by the source platform.
    -   `platform` (Enum): The originating platform.
        -   *Values*: `TEAMS`, `SLACK`, `PIPEFY`, `UNKNOWN`.
    -   `customerId` (String, Optional): The identifier for the customer associated with the transaction.
    -   `timestamp` (ISO8601 String): The timestamp when the event was generated.

---

### 2. BusinessRule

Represents a single business rule fetched from the persistence layer (DynamoDB). This is used to construct the context for the AI prompt.

-   **Source**: `spec.md § Key Entities`
-   **Attributes**:
    -   `ruleId` (String, Primary Identifier): The unique identifier for the rule (e.g., `R-LIMIT-01`).
    -   `description` (String): The natural language description of the rule, which will be injected into the AI prompt.
    -   `priority` (Integer): The priority of the rule, for potential future use in logic.
    -   `active` (Boolean): A flag to indicate if the rule is currently active.
    -   `version` (String): The version identifier for the rule (e.g., timestamp or semantic version).

---

### 3. AgentResponse

Represents the structured JSON output that every AI agent adapter is required to produce. This is the contract for the outbound `IAgentPort`.

-   **Source**: `spec.md § Key Entities`
-   **Attributes**:
    -   `status` (Enum): The classification decided by the agent.
        -   *Values*: `APROVADO`, `BLOQUEADO`, `DUVIDA`.
    -   `ruleId` (String): The ID of the business rule that the agent used to make its decision. Can be `null` if the status is `DUVIDA`.
    -   `confidence` (Float): The agent's confidence in its decision, from 0.0 to 1.0.
    -   `reasoning` (String): A brief, human-readable justification from the model explaining its decision process. This is critical for auditing.

---

### 4. SystemConfiguration

Represents a single feature toggle or configuration parameter stored in DynamoDB.

-   **Source**: `spec.md § Key Entities`
-   **Attributes**:
    -   `configName` (String, Primary Identifier): The name of the configuration key (e.g., `ACTIVE_AGENTS`).
    -   `configValue` (Varies): The value of the configuration. This could be a list of strings for `ACTIVE_AGENTS`, a number for `CACHE_TTL`, etc.

---

### 5. AuditLog

Represents the audit record created when a final decision is made, especially in cases of divergence or failure.

-   **Source**: `spec.md § Key Entities`
-   **Attributes**:
    -   `correlationId` (UUID, Primary Identifier): Links the audit log back to the original `AnalysisRequest`.
    -   `timestamp` (ISO8601 String): When the audit entry was created.
    -   `finalStatus` (Enum): The final outcome of the analysis (`APROVADO`, `BLOQUEADO`, `REVISAO_HUMANA`).
    -   `agentResponses` (List<AgentResponse>): A list containing the full, unaltered response from each AI agent that participated in the analysis. This is crucial for transparency.
    -   `notes` (String, Optional): Any additional notes, such as "Agent Timeout" or "Rule Mismatch".
