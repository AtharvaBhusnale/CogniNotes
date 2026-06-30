# AI Study Assistant

A production-style full-stack AI Study Assistant built with Spring Boot 3, PostgreSQL, JWT auth, React, Tailwind CSS, and an agentic RAG workflow.

## Features

- Signup/login with JWT and role-based access.
- PDF upload, metadata persistence, text extraction, chunking, and embeddings.
- AI notes, quiz generation, flashcards, and document-grounded chat.
- Study analytics and admin system stats.
- Swagger/OpenAPI docs, Docker support, clean layered backend, protected React routes.

## Run Locally

```bash
docker compose up --build
```

Then open:

- Frontend: `http://localhost:5173`
- Backend health: `http://localhost:8080/api/health`
- Swagger: `http://localhost:8080/api/swagger-ui.html`

## Manual Backend Run

```bash
cd backend
mvn spring-boot:run
```

Required services: PostgreSQL at `jdbc:postgresql://localhost:5432/study_assistant`.

## Manual Frontend Run

```bash
cd frontend
npm install
npm run dev
```

## AI Provider

The app defaults to `AI_PROVIDER=mock`, which lets the pipeline run without keys. For OpenAI-compatible APIs:

```bash
AI_PROVIDER=openai
AI_API_KEY=your_key
AI_BASE_URL=https://api.openai.com/v1
AI_CHAT_MODEL=gpt-4o-mini
```

Gemini can be added by implementing another `AiClient` adapter while keeping the same agent interfaces.

## Resume Talking Points

- Clean architecture with DTOs, repositories, services, security, and AI agents separated.
- RAG pipeline: PDF extraction, chunking, embeddings, cosine similarity retrieval, grounded answer generation.
- Secure SaaS-style user isolation: users only access their own documents and generated artifacts.
- Production basics: global exception handling, validation, Swagger docs, Docker Compose, PostgreSQL schema, and responsive UI.

More detail is in `docs/ARCHITECTURE.md` and `docs/API.md`.
