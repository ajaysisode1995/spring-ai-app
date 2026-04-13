# AI Assistant Service

Production-ready Spring AI application with Ollama integration.

## Quick Start

### Prerequisites
- Java 21
- Ollama installed (`ollama serve`)
- Llama 3 model (`ollama pull llama3`)

### Run
```bash
ollama serve
./mvnw spring-boot:run
```

### Test
```bash
curl http://localhost:8080/api/v1/ai/chat?message=Hello
```

### Swagger UI
Open http://localhost:8080/swagger-ui.html

## Documentation
See [docs/PROJECT_DOCUMENTATION.md](docs/PROJECT_DOCUMENTATION.md) for full managerial documentation.

## Project Structure
```
spring-ai-app/
├── pom.xml
├── Dockerfile
├── docs/
│   └── PROJECT_DOCUMENTATION.md     ← Full managerial docs
└── src/
    ├── main/java/com/company/ai/
    │   ├── AiAssistantApplication.java   ← Entry point
    │   ├── config/
    │   │   ├── AiProperties.java         ← App config
    │   │   └── SwaggerConfig.java        ← API docs config
    │   ├── controller/
    │   │   └── AiController.java         ← REST endpoints
    │   ├── dto/
    │   │   ├── ChatRequest.java          ← Request DTO
    │   │   ├── ChatResponse.java         ← Response DTO
    │   │   ├── SummarizeRequest.java     ← Summarize request
    │   │   └── ErrorResponse.java        ← Error response
    │   ├── exception/
    │   │   ├── AiServiceException.java   ← Custom exception
    │   │   └── GlobalExceptionHandler.java ← Error handler
    │   └── service/
    │       └── AiService.java            ← Core AI logic
    ├── main/resources/
    │   ├── application.properties        ← Common config
    │   ├── application-dev.properties    ← Dev profile
    │   └── application-prod.properties   ← Prod profile
    └── test/java/com/company/ai/
        ├── AiAssistantApplicationTests.java
        └── controller/
            └── AiControllerTest.java
```
