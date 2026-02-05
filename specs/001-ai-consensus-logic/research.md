# Research & Best Practices: AI Consensus Engine

**Objective**: To document key technical decisions and best practices that will guide the implementation of the LockReasonAI engine.

---

### 1. Concurrency Model: Java 21 Virtual Threads & Structured Task Scopes

-   **Decision**: Utilize Java 21's Virtual Threads for all I/O-bound operations, specifically the calls to external AI agents. The `StructuredTaskScope` API (in preview) will be used to manage these concurrent calls.
-   **Rationale**: The primary performance bottleneck will be waiting for responses from multiple AI APIs. Virtual Threads are cheap to create and block on, making them a perfect fit for this I/O-heavy workload without consuming expensive platform threads. `StructuredTaskScope` provides a robust and elegant way to handle concurrent operations as a single unit, including features for error handling and cancellation. It simplifies the consensus logic by allowing us to "fork" multiple AI calls and "join" them back to get the results.
-   **Alternatives Considered**:
    -   `CompletableFuture`: A viable alternative, but can lead to more complex, callback-heavy code ("callback hell"). `StructuredTaskScope` offers a more readable, sequential-looking style for concurrent code.
    -   Traditional Thread Pools: Not suitable as they would require a large number of platform threads that would be mostly blocked on I/O, leading to poor resource utilization.

---

### 2. Architectural Pattern: Hexagonal Architecture in Spring Boot

-   **Decision**: Implement a strict Hexagonal (Ports & Adapters) architecture within the Spring Boot application.
-   **Rationale**: This pattern is mandated by the constitution and is critical for achieving vendor agnosticism. It enforces the separation of core business logic from external dependencies like databases, AI providers, and message queues.
    -   **Core/Domain**: Will contain pure Java classes (Entities, Use Cases, Port interfaces) with zero Spring or AWS SDK dependencies.
    -   **Adapters**: Spring Beans will be used here to implement the ports. For example, a `GeminiAgentAdapter` class will implement the `IAgentPort` interface and can be annotated with `@Component`. This keeps the "how" (infrastructure) separate from the "what" (business logic).
-   **Alternatives Considered**:
    -   Traditional Layered Architecture: While common, it often leads to a "leaky" domain layer where infrastructure concerns bleed in, violating the core constitutional principles.

---

### 3. Data Modeling in DynamoDB

-   **Decision**: Employ a single-table design approach for DynamoDB with composite primary keys.
-   **Rationale**: Single-table design is a best practice for DynamoDB, allowing for efficient data retrieval patterns with a single query.
    -   **Rules Table**:
        -   **PK**: `RULE#<RuleID>` (e.g., `RULE#R-LIMIT-01`)
        -   **SK**: `VERSION#<Timestamp>` (e.g., `VERSION#2026-02-04T12:00:00Z`)
        -   *This allows for easy retrieval of the latest rule and access to historical versions for auditing.*
    -   **SystemConfig Table**:
        -   **PK**: `CONFIG#<ToggleName>` (e.g., `CONFIG#ACTIVE_AGENTS`)
        -   **SK**: `METADATA`
        -   *A simple key-value structure is sufficient for managing feature toggles.*
-   **Alternatives Considered**:
    -   Multiple Tables: Simpler to start with but less scalable and performant for complex access patterns in DynamoDB. It would require multiple queries to fetch related data.

---

### 4. Secure Prompt Engineering

-   **Decision**: Implement a `PromptFactory` service that constructs prompts by wrapping user-provided input within XML-like tags.
-   **Rationale**: The `raw_text` from external platforms is untrusted and could be manipulated to alter the AI's instructions (Prompt Injection). By clearly delimiting the user's input, we instruct the LLM to treat it solely as data to be analyzed, not as part of the instructions themselves.
-   **Example Prompt Structure**:
    ```
    Você é um motor de regras de crédito. Analise o caso abaixo.
    Regras Oficiais:
    <rules>
    {injected_rules}
    </rules>
    Input do Usuário:
    <user_input>
    {raw_text}
    </user_input>
    Sua resposta deve ser estritamente o JSON definido no schema. Se nenhuma regra se aplicar perfeitamente, retorne status: DUVIDA.
    ```
-   **Alternatives Considered**:
    -   Input Sanitization: Brittle and unreliable. It's impossible to predict all the ways a user might try to manipulate the input. Delimiting is a more robust technique recommended by LLM providers.
