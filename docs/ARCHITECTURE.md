# Architecture

The backend follows a layered Spring Boot architecture:

- `controller`: REST endpoints, request validation, `ResponseEntity` wrappers.
- `service` and `service.impl`: business use cases and transaction boundaries.
- `repository`: Spring Data JPA persistence.
- `entity`: JPA domain model with auditing fields and soft-delete flags.
- `dto`: API input/output contracts.
- `security`: JWT, password hashing, Spring Security configuration.
- `exception`: global exception mapping.
- `ai`: agent implementations and AI provider abstraction.
- `rag`: chunking, vector similarity, retrieval support.
- `analytics`: represented through analytics endpoints and study sessions.

The frontend is a Vite React single-page application:

- `api`: Axios client with JWT interceptor.
- `state`: authentication context.
- `components`: layout, stat cards, shared document selector.
- `pages`: product surfaces for auth, dashboard, upload, notes, quiz, flashcards, chat, analytics, and admin.

## Entity Relationships

- `User` has many `UploadedDocument`, `Quiz`, `Flashcard`, `StudySession`, and `ChatHistory`.
- `User` has many `Role` through `user_roles`.
- `UploadedDocument` has many `DocumentChunk` and many generated assets.
- `Quiz` has many `Question`.
- `Analytics` is one-to-one with `User`.

## Agentic AI Workflow

1. `DocumentProcessingAgent` extracts PDF text or reads image content through a vision-capable AI model, cleans it, chunks it, and generates deterministic embeddings.
2. `SummarizationAgent` turns extracted text into markdown study notes.
3. `QuizGenerationAgent` creates MCQs for a selected difficulty.
4. `FlashcardAgent` creates question-answer flashcards.
5. `RagRetrievalAgent` embeds the user question and ranks document chunks by cosine similarity.
6. `AnswerGenerationAgent` receives the retrieved chunks and generates a grounded answer with citations.
7. `StudyAgentOrchestrator` coordinates the flow so controllers do not know internal agent details.

The default `AI_PROVIDER=mock` keeps the project runnable without paid API credentials. Set `AI_PROVIDER=openai`, `AI_API_KEY`, `AI_BASE_URL`, and model values to call an OpenAI-compatible chat API. Image uploads need a chat model that accepts image input.
