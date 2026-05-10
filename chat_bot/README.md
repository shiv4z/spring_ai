# RAG Chat Bot Application

A production-ready Spring Boot application that implements Retrieval-Augmented Generation (RAG) for intelligent document-based chat interactions.

## Features

- PDF document upload and processing
- Vector-based document storage using PostgreSQL with pgvector
- AI-powered chat with context from uploaded documents
- Streaming responses using Server-Sent Events (SSE)
- Comprehensive error handling and validation
- API documentation with Swagger/OpenAPI
- Health monitoring with Spring Boot Actuator
- Async document processing

## Tech Stack

- Java 21
- Spring Boot 4.0.6
- Spring AI 2.0.0-M5
- PostgreSQL with pgvector extension
- Ollama for LLM and embeddings
- Apache PDFBox for PDF processing
- Lombok for boilerplate reduction

## Prerequisites

- Java 21 or higher
- Maven 3.8+
- PostgreSQL 14+ with pgvector extension
- Ollama running locally with mistral and all-minilm models

## Setup

1. **Install PostgreSQL with pgvector**

```sql
CREATE DATABASE ragdb;
\c ragdb
CREATE EXTENSION vector;
```

2. **Install and configure Ollama**

```bash
# Install Ollama (visit https://ollama.ai)
ollama pull mistral
ollama pull all-minilm
```

3. **Configure environment variables**

Copy `.env.example` to `.env` and update values:

```bash
cp .env.example .env
```

4. **Build the application**

```bash
mvn clean install
```

5. **Run the application**

```bash
# Development
mvn spring-boot:run

# Production
java -jar target/chat_bot-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

## API Documentation

Once running, access Swagger UI at:
- http://localhost:8080/swagger-ui.html

API endpoints:
- `POST /api/document/upload` - Upload PDF document
- `POST /api/chat` - Chat with AI (streaming response)
- `GET /api/health` - Health check

## Configuration

Key configuration properties in `application.yml`:

```yaml
app:
  ingestion:
    chunk-size: 500        # Text chunk size for embeddings
    chunk-overlap: 50      # Overlap between chunks
    batch-size: 20         # Batch size for vector storage
  chat:
    top-k: 5              # Number of similar documents to retrieve
```

## Production Deployment

1. Use `application-prod.yml` profile
2. Set environment variables for sensitive data
3. Enable HTTPS/TLS
4. Configure proper database connection pooling
5. Set up monitoring and alerting
6. Use a reverse proxy (nginx/Apache)
7. Implement rate limiting
8. Regular security updates

## Security Considerations

- Never commit `.env` file
- Use strong database passwords
- Implement authentication/authorization
- Validate and sanitize all inputs
- Set appropriate file upload limits
- Use HTTPS in production
- Regular dependency updates

## Monitoring

Health endpoints available at:
- `/actuator/health` - Application health
- `/actuator/metrics` - Application metrics
- `/actuator/info` - Application info

## Development

Run in development mode:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## License

[Your License Here]
