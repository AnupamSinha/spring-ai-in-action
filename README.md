# Spring AI in Action — RAG Document Q&A

A working Retrieval Augmented Generation (RAG) application built with **Spring Boot 3.4**, **Spring AI 1.0**, **OpenAI**, and **PGVector**.

Upload PDF documents, ask questions in natural language, and get answers grounded in your actual documents — not hallucinated.

## What This Example Demonstrates

- **Spring AI ChatClient** — fluent API for communicating with AI models
- **QuestionAnswerAdvisor** — Spring AI's built-in RAG advisor
- **PGVector** — PostgreSQL extension for vector similarity search
- **Document Ingestion** — PDF reading, chunking, and embedding
- **REST API** — production-style endpoints for chat, search, and ingestion

## Architecture

```
Client (curl/UI)
    │
    ▼
REST Controller (/api/v1/chat)
    │
    ▼
RagService
    │
    ├──▶ QuestionAnswerAdvisor
    │        │
    │        ├──▶ PGVector (similarity search)
    │        │       returns relevant document chunks
    │        │
    │        └──▶ OpenAI GPT-4o-mini
    │                generates answer using retrieved context
    │
    ▼
ChatResponse (answer + source references)
```

## Prerequisites

- Java 21+
- Docker (for PostgreSQL + PGVector)
- OpenAI API key
- Maven 3.9+

## Configuration

1. Start PostgreSQL with PGVector:

```bash
docker compose up -d
```

2. Set your OpenAI API key:

```bash
export OPENAI_API_KEY=sk-your-key-here
```

## Running the Application

```bash
./mvnw spring-boot:run
```

The app starts on `http://localhost:8080`.

## API Usage

### 1. Ingest Documents

Place PDF files in `src/main/resources/documents/`, then trigger ingestion:

```bash
curl -X POST http://localhost:8080/api/v1/ingest
```

### 2. Ask a Question

```bash
curl -X POST http://localhost:8080/api/v1/chat \
  -H "Content-Type: application/json" \
  -d '{"question": "What are the key features of Spring AI?"}'
```

**Response:**

```json
{
  "answer": "Spring AI provides portable abstractions across AI providers, support for chat models, embeddings, vector stores, and a fluent ChatClient API...",
  "sources": [
    {
      "source": "spring-ai-overview.pdf",
      "snippet": "Spring AI aims to streamline the development..."
    }
  ],
  "timestamp": "2026-08-12T10:30:00"
}
```

### 3. Search Documents (without generating an answer)

```bash
curl "http://localhost:8080/api/v1/search?query=vector+store&topK=3"
```

## Project Structure

```
src/main/java/com/anupam/springai/rag/
├── SpringAiRagApplication.java       # Entry point
├── config/
│   └── AiConfig.java                 # ChatClient bean configuration
├── controller/
│   ├── RagController.java            # REST endpoints
│   └── GlobalExceptionHandler.java   # Error handling
├── model/
│   ├── ChatRequest.java              # Request DTO
│   ├── ChatResponse.java             # Response DTO
│   ├── DocumentReference.java        # Source reference
│   └── IngestionResponse.java        # Ingestion result
└── service/
    ├── RagService.java               # RAG logic (Q&A + search)
    └── DocumentIngestionService.java # PDF ingestion + chunking
```

## Tech Stack

| Component | Technology |
|-----------|-----------|
| Framework | Spring Boot 3.4.1 |
| AI | Spring AI 1.0.0 |
| Model | OpenAI GPT-4o-mini |
| Embeddings | OpenAI text-embedding-3-small |
| Vector Store | PostgreSQL + PGVector |
| Build | Maven |
| Java | 21 |

## License

MIT
