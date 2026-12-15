# Secure Task Management REST API

A Spring Boot REST API for managing personal tasks with a production-style authentication layer: short-lived JWT access tokens, **rotating single-use refresh tokens with reuse detection**, and **Google / GitHub OAuth2 login**. Every task and file belongs to exactly one user and is only reachable by that user.

## Tech stack

| Area | Technology |
|---|---|
| Language / runtime | Java 21 |
| Framework | Spring Boot 3.3.5 (Web, Validation) |
| Security | Spring Security, JWT (JJWT 0.12.5), OAuth2 Client (Google OIDC, GitHub) |
| Persistence | Spring Data JPA (Hibernate), MySQL |
| Build | Maven (wrapper included) |
| Other | Lombok, Jakarta Bean Validation |

## Features

- **Authentication**
    - Username/password registration and login (BCrypt via `DelegatingPasswordEncoder`)
    - Google and GitHub OAuth2 login, mapped into one unified `User` model
    - 15-minute JWT access tokens, 7-day refresh tokens
    - Refresh-token rotation: each refresh token works once; reusing an old one invalidates the whole token family
    - Logout (single session) and logout-all (every session)
- **Tasks**
    - Create, read, update, delete
    - Paginated search: keyword (`q`) over title and description, category filter, start-date range, whitelisted sorting
    - Category list endpoint
- **Attachments**
    - Multi-file upload per task (max 20 per task)
    - File type detected from the file's first bytes, not the client-supplied name or content type
    - Files stored under random UUID names; only safe types (images, PDF, audio, MP4) open inline, everything else downloads
- **Account management**
    - View and update profile
    - Changing a password requires the current password
    - Deleting an account requires the password (or typing `DELETE` for OAuth accounts) and removes the user's files from disk

## Security design

- **Ownership enforced in the query.** The user id always comes from the validated JWT, never from the URL or body. Task and attachment lookups filter by `id AND userId`, and another user's resource returns `404`, so ids can't be probed.
- **Refresh-token rotation with reuse detection.** Tokens are single-use. If an already-used token is presented, the whole family is invalidated, which forces re-login on every device.
- **Safe file handling.** Magic-byte detection, UUID storage names (the original filename never touches the file path), `X-Content-Type-Options: nosniff`, and inline display restricted to a whitelist to prevent stored XSS through uploaded HTML/SVG.
- **Consistent file/DB state.** Files are deleted from disk only after the database transaction commits (`afterCommit`), and a failed upload cleans up any files already written.
- **Input hardening.** DTO-based validation on every request body, page size capped at 50, sort fields whitelisted, `%` and `_` escaped in search so users can't inject wildcards.
- **Secrets from the environment.** No credentials are in the repository.

### Refresh-token flow

```mermaid
sequenceDiagram
    participant C as Client
    participant A as API
    participant DB as MySQL
    C->>A: POST /auth/login
    A->>DB: store refresh token (new family)
    A-->>C: access token (15 min) + refresh token R1
    C->>A: POST /auth/refresh (R1)
    A->>DB: mark R1 used, issue R2 (same family)
    A-->>C: new access token + R2
    Note over C,A: If R1 is ever presented again
    C->>A: POST /auth/refresh (R1)
    A->>DB: reuse detected, invalidate whole family
    A-->>C: 401
```

## Getting started

### Prerequisites

- JDK 21
- MySQL 8 (create an empty database, e.g. `todo_db`)
- Google and/or GitHub OAuth app credentials (only needed for social login)

### Environment variables

| Variable | Description |
|---|---|
| `DB_URL` | e.g. `jdbc:mysql://localhost:3306/todo_db` |
| `DB_USERNAME` | MySQL user |
| `DB_PASSWORD` | MySQL password |
| `JWT_SECRET_KEY` | Long random string (32+ characters) used to sign JWTs |
| `GOOGLE_CLIENT_ID` / `GOOGLE_CLIENT_SECRET` | Google OAuth2 credentials |
| `GITHUB_CLIENT_ID` / `GITHUB_CLIENT_SECRET` | GitHub OAuth2 credentials |
| `FILE_UPLOAD_DIR` | Optional. Where attachments are stored (default `uploads`) |

OAuth redirect URIs to register with each provider:

- Google: `http://localhost:8080/login/oauth2/code/google`
- GitHub: `http://localhost:8080/login/oauth2/code/github`

### Run

```bash
git clone <your-repo-url>
cd TO-DO
./mvnw spring-boot:run
```

The API starts on `http://localhost:8080`. Tables are created automatically on first run.

## API reference

All endpoints except those under **Auth** need the header `Authorization: Bearer <accessToken>`.

### Auth

| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/register` | Create an account |
| POST | `/auth/login` | Returns access + refresh token |
| POST | `/auth/refresh` | Exchange a refresh token for a new pair |
| POST | `/auth/logout` | End one session (body: refresh token) |
| POST | `/auth/logout-all` | End every session of the current user |
| GET | `/oauth2/authorization/google` | Start Google login |
| GET | `/oauth2/authorization/github` | Start GitHub login |

```http
POST /auth/register
{ "username": "alok_16", "password": "StrongPass123", "email": "alok@example.com" }
```

```http
POST /auth/login
{ "username": "alok_16", "password": "StrongPass123" }
```
```json
{ "accessToken": "eyJ...", "refreshToken": "9f2c...", "id": 1 }
```

### User

| Method | Endpoint | Description |
|---|---|---|
| GET | `/user/me` | Current profile |
| PUT | `/user/update` | Change username, email, avatar or password |
| DELETE | `/user/delete` | Delete the account (password or `DELETE` confirmation) |
| POST | `/user/logout` | Clear the server-side security context |

### Tasks

| Method | Endpoint | Description |
|---|---|---|
| POST | `/tasks` | Create a task |
| GET | `/tasks` | Search, filter, sort and paginate your tasks |
| GET | `/tasks/categories` | Your distinct categories |
| GET | `/tasks/{id}` | One task |
| PUT | `/tasks/{id}` | Update a task |
| DELETE | `/tasks/{id}` | Delete a task and its files |

```http
POST /tasks
{
  "category": "Work",
  "title": "Prepare interview notes",
  "description": "Spring Security and JPA revision",
  "link": "https://example.com",
  "taskDetails": { "startDate": "2026-12-20", "endDate": "2026-12-22" }
}
```

`GET /tasks` query parameters:

| Param | Default | Notes |
|---|---|---|
| `q` | | Case-insensitive match on title or description |
| `category` | | Exact match, case-insensitive |
| `from`, `to` | | `yyyy-MM-dd`, filter on start date |
| `page` | `0` | |
| `size` | `10` | Capped at 50 |
| `sortBy` | `id` | `id`, `title`, `category`, `startDate`, `endDate` |
| `dir` | `desc` | `asc` or `desc` |

Example: `GET /tasks?q=spring&category=Work&from=2026-12-01&sortBy=startDate&dir=asc&page=0&size=10`

### Attachments

| Method | Endpoint | Description |
|---|---|---|
| POST | `/tasks/{taskId}/attachments` | Upload (multipart, field name `files`, repeatable) |
| GET | `/tasks/{taskId}/attachments` | List attachments |
| GET | `/tasks/{taskId}/attachments/{id}` | View inline if safe, otherwise download. Add `?download=true` to force download |
| DELETE | `/tasks/{taskId}/attachments/{id}` | Delete an attachment |

Limits: 100 MB per file, 300 MB per request, 20 attachments per task.

### Errors

Errors return JSON in a consistent shape:

```json
{ "error": "Task not found" }
```

Validation failures return a map of field names to messages. Common codes: `400` validation, `401` missing/invalid/expired token, `404` not found or not yours, `409` conflict (duplicate username/email), `413` file too large.

## Project structure

```
src/main/java/com/example
├── controller/      REST endpoints (Auth, User, Task, Attachment)
├── service/         Business logic (tokens, tasks, search specs, attachments)
├── repo/            Spring Data JPA repositories
├── entity/          JPA entities (User, Task, TaskDetails, Attachment, RefreshToken)
├── dto/             Request/response objects with validation
├── securityconfig/  Security filter chain, JWT filter and utils, OAuth2 handlers
├── file/            File storage and type detection
└── exception/       Global exception handling
```

## Roadmap

- [ ] Integration tests (ownership rules, refresh-token reuse, upload type detection)
- [ ] OpenAPI / Swagger documentation
- [ ] Docker Compose setup (app + MySQL)
- [ ] Flyway database migrations
- [ ] Hash refresh tokens at rest

## Author

**Alok** — [GitHub](https://github.com/your-username) · [LinkedIn](https://linkedin.com/in/your-profile)