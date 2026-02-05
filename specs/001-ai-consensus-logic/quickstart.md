# Quickstart: LockReasonAI Engine

**Objective**: To provide instructions for a developer to set up and run the core application with mocked dependencies for local testing.

---

### Prerequisites

-   Java 21 JDK
-   Apache Maven 3.8+
-   Docker and Docker Compose (for local dependencies)
-   An AWS account with credentials configured locally (for Testcontainers)

---

### 1. Local Dependencies

The system uses AWS DynamoDB and SQS. You can run these locally using Docker. A `docker-compose.yml` file will be provided in the root of the project.

```yaml
# docker-compose.yml (example)
version: '3.8'
services:
  dynamodb-local:
    image: amazon/dynamodb-local:latest
    container_name: dynamodb-local
    ports:
      - "8000:8000"
  localstack:
    image: localstack/localstack:latest
    container_name: localstack-main
    ports:
      - "4566:4566"
    environment:
      - SERVICES=sqs
```

**To start local dependencies:**
```bash
docker-compose up -d
```

---

### 2. Application Configuration

The application is configured via `src/main/resources/application.yml`. For local development, you will need to point the AWS SDK to the local Docker containers.

```yaml
# application-local.yml (example)
aws:
  endpoint: http://localhost:8000 # For DynamoDB
  sqs:
    endpoint: http://localhost:4566
  region: us-east-1
```

---

### 3. Building and Running the Application

1.  **Build the project:**
    ```bash
    mvn clean install
    ```

2.  **Run the application (with the 'local' profile):**
    ```bash
    mvn spring-boot:run -Dspring-boot.run.profiles=local
    ```

---

### 4. Interacting with the Service (Mocked Adapters)

By default, the `local` profile should activate `MockAgentAdapter`s for the AI providers. This allows you to test the hexagonal flow without making real API calls.

**Send a test request:**

You can use `curl` or any API client to send a request to the inbound webhook.

```bash
curl -X POST http://localhost:8080/v1/analyze 
-H "Content-Type: application/json" 
-d '{
  "correlationId": "a1b2c3d4-e5f6-7890-1234-56789abcdef0",
  "rawText": "Limite de crédito excedido pelo cliente na compra.",
  "platform": "PIPEFY",
  "timestamp": "2026-02-04T10:00:00Z"
}'
```

**Expected Behavior**:
- The application will receive the request.
- The `AnaliseUseCase` will be invoked.
- It will call the outbound `IAgentPort`.
- The `MockAgentAdapter` will return a pre-configured response.
- The `ConsensusEngine` will process the mock responses.
- Depending on the mock setup, a message may be sent to the local SQS queue or a final status will be logged.
