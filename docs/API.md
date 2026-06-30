# API Documentation

Swagger UI is available at `http://localhost:8080/api/swagger-ui.html`.

## Auth

- `POST /api/auth/register`
- `POST /api/auth/login`

Both return a JWT token. Send it as `Authorization: Bearer <token>`.

## Study APIs

- `POST /api/documents/upload` multipart PDF or image upload with optional `category`
- `GET /api/documents?page=0&size=12&sort=createdAt,desc`
- `POST /api/documents/{documentId}/notes`
- `POST /api/quizzes/generate`
- `POST /api/flashcards/generate/{documentId}`
- `POST /api/chat`
- `GET /api/analytics`

## Admin APIs

- `GET /api/admin/stats`
- `GET /api/admin/users`

Admin APIs require `ROLE_ADMIN`.
